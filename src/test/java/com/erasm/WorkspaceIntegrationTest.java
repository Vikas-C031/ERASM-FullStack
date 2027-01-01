package com.erasm;

import com.erasm.entity.Role;
import com.erasm.enums.RoleType;
import com.erasm.repository.EmployeeRepository;
import com.erasm.repository.RoleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.datasource.url=${ERASM_TEST_URL}", "spring.jpa.hibernate.ddl-auto=update", "ERASM_SETUP_KEY=integration-tests-only-key-value"})
@AutoConfigureMockMvc(printOnlyOnFailure = false, print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named = "ERASM_TEST_URL", matches = "jdbc:mysql://(localhost|127.0.0.1):[0-9]+/erasm_qa_[a-z0-9_]+")
@Transactional
class WorkspaceIntegrationTest {
    @Autowired MockMvc mvc;
    @org.springframework.beans.factory.annotation.Value("${ERASM_SETUP_KEY:}") String setupKey;
    @Autowired ObjectMapper json;
    @Autowired EmployeeRepository employees;
    @Autowired RoleRepository roles;

    private JsonNode call(MockHttpServletRequestBuilder request, String token, Object body, int expected) throws Exception {
        if (token != null) request.header("Authorization", "Bearer " + token);
        if (body != null) request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsBytes(body));
        var result = mvc.perform(request).andExpect(status().is(expected)).andReturn();
        return json.readTree(result.getResponse().getContentAsByteArray());
    }

    private Role role(RoleType type) {
        return roles.findByRoleName(type).orElseGet(() -> {
            Role role = new Role();
            role.setRoleName(type);
            return roles.saveAndFlush(role);
        });
    }

    private record Account(String token, long id) {}

    private Account account(RoleType type) throws Exception {
        role(RoleType.EMPLOYEE);
        String name = UUID.randomUUID().toString();
        var profile = Map.of("username", name, "password", "Sample1234", "firstName", "Test",
                "lastName", "Member", "email", name + "@example.org",
                "phone", "9" + ThreadLocalRandom.current().nextInt(100000000, 999999999));
        var user = call(post("/auth/register"), null, profile, 201);
        assertEquals("EMPLOYEE", user.path("role").asText());
        long id = user.path("employeeId").asLong();
        var employee = employees.findById(id).orElseThrow();
        employee.setRole(role(type));
        employees.saveAndFlush(employee);
        var login = call(post("/auth/login"), null, Map.of("username", name, "password", "Sample1234"), 200);
        assertEquals(type.name(), login.path("role").asText());
        return new Account(login.path("token").asText(), id);
    }

    private long project(String token) throws Exception {
        var body = Map.of("projectCode", UUID.randomUUID().toString().substring(0, 12),
                "projectName", "Planning", "clientName", "Client", "technologyStack", "Java",
                "budget", 1000, "status", "ACTIVE", "startDate", java.time.LocalDate.now().minusYears(1).toString(), "endDate", java.time.LocalDate.now().plusYears(1).toString());
        return call(post("/projects"), token, body, 201).path("id").asLong();
    }

    private long skill(String token) throws Exception {
        String name = UUID.randomUUID().toString();
        var saved = call(post("/skills"), token, Map.of("skillName", name, "category", "Old"), 201);
        long id = saved.path("id").asLong();
        var edit = call(put("/skills/" + id), token, Map.of("skillName", name, "category", "New"), 200);
        assertEquals("New", edit.path("category").asText());
        return id;
    }

    @Test
    void logoutRevokesOnlyThatSession() throws Exception {
        var first = account(RoleType.EMPLOYEE);
        var other = account(RoleType.EMPLOYEE);
        call(get("/me"), first.token(), null, 200);
        call(post("/auth/logout"), first.token(), null, 204);
        call(get("/me"), first.token(), null, 401);
        call(get("/me"), other.token(), null, 200);
    }

    @Test
    void passwordChangeExpiresCurrentToken() throws Exception {
        var user = account(RoleType.EMPLOYEE);
        call(put("/me/change-password"), user.token(),
                Map.of("currentPassword","Sample1234","newPassword","NewSample1234"), 200);
        call(get("/me"), user.token(), null, 401);
    }

    @Test
    void personalSkillsAreIsolated() throws Exception {
        var admin = account(RoleType.ADMIN);
        var user = account(RoleType.EMPLOYEE);
        var other = account(RoleType.EMPLOYEE);
        var data = Map.of("employeeId", other.id(), "skillId", skill(admin.token()),
                "skillLevel","EXPERT", "yearsOfExperience",3);
        var saved = call(post("/me/employee-skills"), user.token(), data, 200);
        assertEquals(1, call(get("/me/employee-skills"), user.token(), null, 200).size());
        assertEquals(0, call(get("/me/employee-skills"), other.token(), null, 200).size());
        call(get("/employee-skills"), other.token(), null, 403);
        call(put("/me/employee-skills/" + saved.path("id").asLong()), other.token(), data, 403);
    }

    @Test
    void auditorsCanReadReportsButCannotModifyProjects() throws Exception {
        String token = account(RoleType.AUDITOR).token();
        for (var path : new String[]{"/dashboard","/dashboard/bench","/dashboard/skills","/dashboard/projects",
                "/dashboard/resource-requests","/dashboard/employee-options","/dashboard/project-options","/audit-logs"}) {
            call(get(path), token, null, 200);
        }
        call(post("/projects"), token, Map.of(), 403);
    }

    @Test
    void managerWorkflowRecordsTheReviewer() throws Exception {
        var delivery = account(RoleType.DELIVERY_MANAGER);
        var manager = account(RoleType.RESOURCE_MANAGER);
        var admin = account(RoleType.ADMIN);
        long projectId = project(delivery.token());
        var data = Map.of("projectId",projectId,"requestedByEmployeeId",admin.id(),
                "skillId",skill(admin.token()),"requestedRole","Lead","experienceRequired",1,
                "numberOfResources",1,"priority","HIGH");
        var draft = call(post("/resource-requests"), delivery.token(), data, 201);
        assertEquals(delivery.id(), draft.path("requestedByEmployeeId").asLong());
        String path = "/resource-requests/" + draft.path("id").asLong();
        call(put(path + "/submit"), delivery.token(), null, 200);
        call(put(path + "/approve"), delivery.token(), null, 403);
        for (String action : new String[]{"review","approve"}) {
            call(put(path + "/" + action), manager.token(), null, 200);
        }
        call(put("/me"),delivery.token(),Map.of("firstName","Alex","lastName","Tester","experience",3,"phone",phone()),200);
        call(post("/me/employee-skills"),delivery.token(),Map.of("skillId",data.get("skillId"),
                "skillLevel","EXPERT","yearsOfExperience",2),200);
        var job = new java.util.HashMap<>(allocation(delivery.id(), projectId, 40));
        job.put("requestId", draft.path("id").asLong());
        job.put("skillId",data.get("skillId"));
        call(post("/allocations"), manager.token(), job, 201);
        call(put(path + "/allocate"),manager.token(),null,200);
        call(put(path + "/complete"),manager.token(),null,200);
        assertEquals("COMPLETED",call(get(path),admin.token(),null,200).path("status").asText());
        var actor = employees.findById(manager.id()).orElseThrow().getEmployeeCode();
        boolean recorded = false;
        for (var event : call(get("/audit-logs"),admin.token(),null,200)) {
            if (event.path("employeeCode").asText().equals(actor)
                    && event.path("entityName").asText().equals("Resource Request")
                    && event.path("entityId").equals(draft.path("id"))) recorded = true;
        }
        assertTrue(recorded);
    }

    private Map<String,Object> allocation(long employee, long project, int pct) {
        return Map.of("employeeId",employee,"projectId",project,"projectRole","Lead",
                "startDate",java.time.LocalDate.now().minusYears(1).toString(),"endDate",java.time.LocalDate.now().plusYears(1).toString(),"allocationPercentage",pct);
    }

    @Test
    void allocationsRespectCapacityAndReleasedHistory() throws Exception {
        var admin = account(RoleType.ADMIN);
        String token = admin.token();
        long a = project(token), b = project(token);
        var first = allocation(admin.id(), a, 60);
        long id = call(post("/allocations"),token,first,201).path("id").asLong();
        call(put("/allocations/"+id+"/release"),token,null,200);
        call(post("/allocations"),token,first,201);
        call(post("/allocations"),token,allocation(admin.id(),b,40),201);
        assertEquals(100,call(get("/dashboard/utilization/"+admin.id()),token,null,200).asInt());
        call(post("/allocations"),token,allocation(admin.id(),project(token),1),400);
    }

    private String unique() {
        return UUID.randomUUID().toString().substring(0, 12);
    }

    private String phone() {
        return "8" + ThreadLocalRandom.current().nextInt(100000000, 999999999);
    }

    @Test
    void adminMaintainsDirectoryAndEditsUsersWithoutResettingPasswords() throws Exception {
        String token = account(RoleType.ADMIN).token();
        String name = unique();
        long roleId = role(RoleType.EMPLOYEE).getId();
        var profile = new java.util.HashMap<String,Object>(Map.of("employeeCode", name, "roleId", roleId,
                "firstName", "Taylor", "lastName",name,"email",name+"@example.org","phone",phone(),
                "department","Engineering","designation","Developer","experience",2,"joiningDate","2025-01-01"));
        long employee = call(post("/employees"),token,profile,201).path("id").asLong();
        String path = "/employees/"+employee;
        profile.put("experience", 4);
        call(put(path),token,profile,200);
        assertEquals(4,call(get(path),token,null,200).path("experience").asInt());
        assertEquals(1,call(get("/employees/search?name="+name),token,null,200).size());
        for (String search : new String[]{"/employees","/employees/role/"+roleId,"/employees/department/Engineering",
                "/roles","/roles/"+roleId}) assertFalse(call(get(search),token,null,200).isEmpty());

        var user = new java.util.HashMap<String,Object>(Map.of("employeeId",employee,"username",name,
                "password","MyPassword123","email",name+"@example.org"));
        String accountPath = "/users/" + call(post("/users"),token,user,201).path("id").asLong();
        user.remove("password");
        user.put("email", "edited"+name+"@example.org");
        call(put(accountPath),token,user,200);
        assertFalse(call(get(accountPath),token,null,200).has("password"));
        assertFalse(call(get("/users"),token,null,200).isEmpty());
        call(post("/auth/login"),null,Map.of("username",name,"password","MyPassword123"),200);
        call(put(accountPath+"/change-password"),token,
                Map.of("currentPassword","MyPassword123","newPassword","OtherPass123"),204);
        call(delete(accountPath),token,null,204);
        // The login audit now references this employee. Delete a separate unlinked profile.
        profile.put("employeeCode",unique());
        profile.put("email",unique()+"@example.org");
        profile.put("phone",phone());
        long unused = call(post("/employees"),token,profile,201).path("id").asLong();
        call(delete("/employees/"+unused),token,null,204);
    }

    @Test
    void employeeMaintainsPersonalProfileAndCertificates() throws Exception {
        var admin = account(RoleType.ADMIN);
        var me = account(RoleType.EMPLOYEE);
        var profile = Map.of("firstName","New","lastName","Person","experience",3,"phone",phone(),"roleId",1);
        var edited = call(put("/me"),me.token(),profile,200);
        assertEquals("EMPLOYEE",edited.path("roleName").asText());
        String name = unique();
        var certificate = new java.util.HashMap<String,Object>(Map.of("certificationName",name,"issuingOrganization","Example",
                "certificateNumber",unique(),"issueDate","2020-01-01","expiryDate","2021-01-01"));
        long id = call(post("/me/certifications"),me.token(),certificate,200).path("id").asLong();
        call(put("/me/certifications/"+id),me.token(),certificate,200);
        assertEquals(1,call(get("/me/certifications"),me.token(),null,200).size());
        String token = admin.token();
        for(String path : new String[]{"","/employee/"+me.id(),"/expired","/search?name="+name}) {
            assertFalse(call(get("/certifications"+path),token,null,200).isEmpty());
        }
        String path = "/certifications/"+id;
        assertEquals(name,call(get(path),token,null,200).path("certificationName").asText());
        certificate.put("employeeId",me.id());
        call(put(path),token,certificate,200);
        call(delete(path),token,null,204);
        // Simulate the request boundary inside this rollback-only test transaction.
        employees.flush();
        long created = call(post("/certifications"),token,certificate,201).path("id").asLong();
        assertNotEquals(id,created);
    }

    @Test
    void employeeSkillFiltersAndHistory() throws Exception {
        var admin = account(RoleType.ADMIN);
        String token = admin.token();
        long skill = skill(token);
        var assignment = Map.of("employeeId",admin.id(),"skillId",skill,"skillLevel","ADVANCED","yearsOfExperience",2);
        long id = call(post("/employee-skills"),token,assignment,201).path("id").asLong();
        String path = "/employee-skills/"+id;
        call(put(path),token,assignment,200);
        for(String url : new String[]{path,"/employee-skills","/employee-skills/employee/"+admin.id(),
                "/employee-skills/skill/"+skill,"/skills","/skills/"+skill,"/dashboard/skills",
                "/audit-logs/entity/EmployeeSkill","/audit-logs/action/CREATE"}) {
            assertFalse(call(get(url),token,null,200).isEmpty(),url);
        }
        call(delete(path),token,null,204);
        call(delete("/skills/"+skill),token,null,204);
    }

    @Test
    void reassignmentReportsAndProjectClosure() throws Exception {
        var admin = account(RoleType.ADMIN);
        String token = admin.token();
        long a = project(token), b = project(token);
        String path = "/allocations/" + call(post("/allocations"),token,allocation(admin.id(),a,30),201).path("id").asLong();
        call(put(path),token,allocation(admin.id(),a,50),200);
        call(put(path+"/reallocate"),token,allocation(admin.id(),b,40),200);
        assertEquals(40,call(get(path),token,null,200).path("allocationPercentage").asInt());
        for (String url : new String[]{"/allocations","/allocations/employee/"+admin.id(),"/allocations/project/"+b,
                "/me/allocations","/dashboard/project/"+b,"/projects","/projects/search?name=Planning","/projects/status/ACTIVE"}) {
            assertFalse(call(get(url),token,null,200).isEmpty(),url);
        }
        call(put(path+"/release"),token,null,200);
        var project = (com.fasterxml.jackson.databind.node.ObjectNode)call(get("/projects/"+b),token,null,200);
        project.put("status","COMPLETED");
        assertEquals("COMPLETED",call(put("/projects/"+b),token,project,200).path("status").asText());
        call(delete(path),token,null,204);
        call(delete("/projects/"+b),token,null,204);
    }

    @Test
    void rejectionAndRequestSearch() throws Exception {
        var admin = account(RoleType.ADMIN);
        String token = admin.token();
        long project = project(token);
        var data = Map.of("projectId",project,"requestedByEmployeeId",admin.id(),"skillId",skill(token),
                "requestedRole","Engineer","experienceRequired",1,"numberOfResources",1,"priority","LOW");
        String path = "/resource-requests/" + call(post("/resource-requests"),token,data,201).path("id").asLong();
        call(put(path),token,data,200);
        for (String action : new String[]{"submit","review","reject"}) call(put(path+"/"+action),token,null,200);
        assertEquals("REJECTED",call(get(path),token,null,200).path("status").asText());
        for (String suffix : new String[]{"","/status/REJECTED","/project/"+project,"/employee/"+admin.id(),
                "/project/"+project+"/status/REJECTED"}) {
            assertFalse(call(get("/resource-requests"+suffix),token,null,200).isEmpty());
        }
        call(delete(path),token,null,204);
    }
    @Test
    void capacityUsesInclusiveIntervalsAndIgnoresPastAndFutureWorkToday() throws Exception {
        var a = account(RoleType.ADMIN);
        String token = a.token();
        long project = project(token);
        var today = java.time.LocalDate.now();
        for (int offset : new int[]{-10, 10}) {
            var slot = new java.util.HashMap<>(allocation(a.id(), project, 70));
            slot.put("startDate",today.plusDays(offset).toString());
            slot.put("endDate",today.plusDays(offset+2).toString());
            call(post("/allocations"), token, slot,201);
        }
        assertEquals(0,call(get("/dashboard/utilization/"+a.id()),token,null,200).asInt());
        call(post("/allocations"),token,allocation(a.id(),project(token),30),201);
        assertEquals(30,call(get("/dashboard/utilization/"+a.id()),token,null,200).asInt());
        var range = call(get("/dashboard/availability?start="+today+"&end="+today.plusDays(10)),token,null,200);
        var code = employees.findById(a.id()).orElseThrow().getEmployeeCode();
        assertTrue(range.findValuesAsText("employeeCode").contains(code));
        for(var row : range) if(code.equals(row.get("employeeCode").asText()))
            assertEquals(0,row.get("availablePercentage").asInt());
        var edge = new java.util.HashMap<>(allocation(a.id(),project(token),1));
        edge.put("startDate",today.plusDays(12).toString());
        call(post("/allocations"),token,edge,400);
    }

    @Test
    void actualHoursAreWeightedAndPrivate() throws Exception {
        var employee = account(RoleType.EMPLOYEE);
        var auditor = account(RoleType.AUDITOR);
        var day = java.time.LocalDate.now();
        var first = Map.of("workDate",day.toString(),"totalHours",8,"billableHours",7,"benchHours",1);
        String path = "/me/timesheets/"+call(post("/me/timesheets"),employee.token(),first,201).get("id").asLong();
        call(put(path),employee.token(),first,200);
        call(post("/me/timesheets"),employee.token(),Map.of("workDate",day.minusDays(1).toString(),
                "totalHours",2,"billableHours",0,"benchHours",2),201);
        assertEquals(2,call(get("/me/timesheets"),employee.token(),null,200).size());
        String report = "/dashboard/hours?start="+day.minusDays(1)+"&end="+day;
        var summary = call(get(report),auditor.token(),null,200);
        var code = employees.findById(employee.id()).orElseThrow().getEmployeeCode();
        assertTrue(summary.findValuesAsText("employeeCode").contains(code));
        for(var r:summary) if (code.equals(r.get("employeeCode").asText())) {
            assertEquals(70,r.get("billablePercentage").asDouble());
            assertEquals(30,r.get("benchPercentage").asDouble());
        }
        call(get(report),employee.token(),null,403);
        call(delete(path),employee.token(),null,204);
        call(put(path),auditor.token(),first,404);
    }

    @Test
    void unrelatedProjectStaffCannotFulfilRequests() throws Exception {
        var a = account(RoleType.ADMIN);
        var token = a.token();
        long project = project(token), coding = skill(token), web = skill(token);
        var request = Map.of("projectId",project,"requestedByEmployeeId",a.id(),"skillId",coding,
                "requestedRole","Lead","experienceRequired",2,"numberOfResources",1,"priority","HIGH",
                "additionalSkills",java.util.List.of(Map.of("skillId",web,"requestedRole","Designer",
                        "experienceRequired",2,"numberOfResources",2)));
        var draft = call(post("/resource-requests"),token,request,201);
        assertEquals(3,draft.get("totalPeople").asInt());
        String path = "/resource-requests/"+draft.get("id").asLong();
        call(put(path),token,request,200);
        for(String step:new String[]{"submit","review","approve"}) call(put(path+"/"+step),token,null,200);
        call(post("/allocations"),token,allocation(a.id(),project,100),201);
        call(put(path+"/allocate"),token,null,400);
    }

    @Test
    void dailyHoursCannotExceedTotal() throws Exception {
        var e = account(RoleType.EMPLOYEE);
        call(post("/me/timesheets"),e.token(),Map.of("workDate",java.time.LocalDate.now().toString(),
                "totalHours",8,"billableHours",7,"benchHours",2),400);
    }
    @Test
    void setupIsKeyProtectedAndClosesAfterFirstAdmin() throws Exception {
        var data = new java.util.HashMap<String,Object>(Map.of("username",unique(),"password","Example123",
                "firstName","First","lastName","Admin","phone",phone(),"email",unique()+"@example.org",
                "setupKey",setupKey));
        assertTrue(call(get("/auth/setup"),null,null,200).asBoolean());
        assertEquals("ADMIN",call(post("/auth/register"),null,data,201).get("role").asText());
        assertFalse(call(get("/auth/setup"),null,null,200).asBoolean());
        data.put("username",unique());
        data.put("email",unique()+"@example.org");
        data.put("phone",phone());
        call(post("/auth/register"),null,data,403);
    }

    @Test
    void setupRejectsUnknownKey() throws Exception {
        call(post("/auth/register"),null,Map.of("username",unique(),"password","Example123",
                "firstName","First","lastName","Admin","phone",phone(),"email",unique()+"@example.org",
                "setupKey","incorrect"),403);
    }

    @Test
    void twoSkillsRequireDistinctQualifiedPeopleAndReleaseReopensTheRequest() throws Exception {
        var admin = account(RoleType.ADMIN);
        var member = account(RoleType.EMPLOYEE);
        String token = admin.token();
        long p = project(token), coding = skill(token), design = skill(token);
        var demand = Map.of("projectId",p,"requestedByEmployeeId",admin.id(),"skillId",coding,
                "requestedRole","Lead","experienceRequired",2,"numberOfResources",1,"priority","HIGH",
                "additionalSkills",java.util.List.of(Map.of("skillId",design,"requestedRole","Designer",
                        "experienceRequired",2,"numberOfResources",1)));
        long id = call(post("/resource-requests"),token,demand,201).get("id").asLong();
        String path = "/resource-requests/"+id;
        for(String step:new String[]{"submit","review","approve"}) call(put(path+"/"+step),token,null,200);
        for(var person : java.util.List.of(admin,member)) {
            long skill = person == admin ? coding : design;
            call(put("/me"),person.token(),Map.of("firstName","Test","lastName","Member","experience",4,"phone",phone()),200);
            call(post("/me/employee-skills"),person.token(),Map.of("skillId",skill,"skillLevel","ADVANCED",
                    "yearsOfExperience",3),200);
            var job = new java.util.HashMap<>(allocation(person.id(),p,50));
            job.put("requestId",id);
            job.put("skillId",skill);
            if (person == member) job.put("projectRole","Designer");
            long assignment = call(post("/allocations"),token,job,201).get("id").asLong();
            if (person == member) {
                call(put(path+"/allocate"),token,null,200);
                call(put("/allocations/"+assignment+"/release"),token,null,200);
                assertEquals("APPROVED",call(get(path),token,null,200).get("status").asText());
            }
        }
    }
}
