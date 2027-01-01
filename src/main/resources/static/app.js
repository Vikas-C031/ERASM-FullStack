"use strict";
const $ = (s) => document.querySelector(s),
  app = $("#app"),
  modal = $("dialog");
const esc = (v) =>
  String(v ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
const words = (s) => s.split(" ");
const human = (s) =>
  String(s)
    .replace(/([a-z])([A-Z])/g, "$1 $2")
    .replaceAll("_", " ")
    .toLowerCase()
    .replace(/^./, (c) => c.toUpperCase());
const label = (k) =>
  ({
    employeeID: "Employee",
    employeeId: "Employee",
    projectId: "Project",
    requestedByEmployeeId: "Requested by",
    roleId: "Role",
    skillId: "Skill",
    experience: "Experience (years)",
    experienceRequired: "Experience required (years)",
    numberOfResources: "People needed",
    allocationPercentage: "Allocation (%)",
    certificateUrl: "Certificate URL",
    requestedByEmployeeName: "Requested by",
    id: "ID",
    entityId: "Entity ID",
  })[k] || human(k);
const paths = {
  dashboard: "M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3zM14 14h7v7h-7z",
  employees:
    "M16 21v-2a5 5 0 00-5-5H7a5 5 0 00-5 5v2M13 7a4 4 0 11-8 0 4 4 0 018 0M17 4a4 4 0 010 7m1 4q4 0 4 6",
  projects: "M3 6h7l2 2h9v12H3zM3 6V4h7l2 2",
  "resource-requests": "M9 5H5v16h14V5h-4M9 3h6v4H9zM9 12h6m-6 4h4",
  allocations: "M4 7h16l-4-4M20 17H4l4 4",
  skills: "M12 2l10 6-10 6L2 8zM2 13l10 6 10-6",
  "employee-skills":
    "M3 20v-2a5 5 0 015-5h2a5 5 0 015 5v2M13 6a4 4 0 11-8 0 4 4 0 018 0M16 11l2 2 4-5",
  certifications: "M19 9A7 7 0 115 9a7 7 0 0114 0M8 15l-1 7 5-3 5 3-1-7",
  reports: "M4 20V10m8 10V3m8 17v-6",
  users: "M20 21a8 8 0 00-16 0M16 7a4 4 0 11-8 0 4 4 0 018 0",
  roles: "M12 2l9 4q0 12-9 16Q3 18 3 6zM8 11l3 3 5-5",
  "audit-logs": "M3 12a9 9 0 109-9q-5 0-9 5m0-5v5h5m4-1v6l4 2",
  logout: "M10 4H4v16h6m-1-8h12l-4-4m4 4-4 4",
  menu: "M3 6h18M3 12h18M3 18h18",
  eye: "M2 12Q12 -4 22 12Q12 28 2 12M15 12a3 3 0 11-6 0 3 3 0 016 0",
  lock: "M5 10h14v11H5zM8 10V7a4 4 0 018 0v3",
  arrow: "M4 12h16l-6-6m6 6-6 6",
  plus: "M4 12h16M12 4v16",
  close: "M6 6l12 12M18 6L6 18",
  download: "M12 3v12l5-5m-5 5-5-5M4 16v5h16v-5",
};
const icon = (k) =>
  `<svg aria-hidden="true" viewBox="0 0 24 24"><path d="${paths[k]}"/></svg>`;
const brand = `<div class="brand"><svg viewBox="0 0 32 32"><path stroke="none" fill="currentColor" d="M1 9L16 1l15 8-15 8zM1 16l5-3 10 5.5L26 13l5 3-15 8zM1 23l5-3 10 5.5L26 20l5 3-15 8z"/></svg>ERASM</div>`;
const req = "resource-requests",
  prof = "employee-skills",
  audit = "audit-logs";
paths.me = paths.users;
paths.timesheets = "M21 12a9 9 0 11-18 0 9 9 0 0118 0M12 7v5l4 2";
const names = {
  timesheets: "Timesheets",
  me: "My profile",
  dashboard: "Overview",
  employees: "Employees",
  skills: "Skills",
  [prof]: "Employee skills",
  certifications: "Certifications",
  projects: "Projects",
  [req]: "Resource requests",
  allocations: "Allocations",
  reports: "Reports",
  users: "Users",
  roles: "Roles",
  [audit]: "Audit logs",
};
const fields = {
  timesheets: "workDate totalHours billableHours benchHours",
  me: "firstName lastName phone experience",
  employees:
    "employeeCode roleId firstName lastName email phone department designation experience joiningDate",
  skills: "skillName category",
  [prof]: "employeeId skillId skillLevel yearsOfExperience",
  certifications:
    "employeeId certificationName issuingOrganization certificateNumber issueDate expiryDate certificateUrl",
  projects:
    "projectCode projectName clientName technologyStack startDate endDate budget status",
  [req]:
    "projectId skillId requestedRole requestedByEmployeeId experienceRequired numberOfResources priority",
  allocations:
    "employeeID projectId projectRole allocationPercentage startDate endDate",
  users: "username email employeeId password",
  roles: "roleName",
  password: "currentPassword newPassword",
};
const columns = {
  timesheets: "workDate totalHours billableHours benchHours",
  employees: "fullName employeeCode department designation roleName",
  skills: "skillName category",
  [prof]: "employeeName skillName category skillLevel yearsOfExperience",
  certifications:
    "certificationName employeeName issuingOrganization issueDate expiryDate",
  projects: "projectName projectCode clientName startDate endDate status",
  [req]: "projectName requestedRole skillName totalPeople priority status",
  allocations:
    "employeeName projectName projectRole allocationPercentage startDate endDate period",
  users: "username email employeeName enabled",
  roles: "roleName",
  [audit]: "actionTime employeeName action entityName entityId description",
};
const enums = {
  roleName: "ADMIN EMPLOYEE RESOURCE_MANAGER DELIVERY_MANAGER AUDITOR",
  skillLevel: "BEGINNER INTERMEDIATE ADVANCED EXPERT",
  priority: "LOW MEDIUM HIGH CRITICAL",
  status: "PLANNED ACTIVE ON_HOLD COMPLETED",
  requestStatus: "DRAFT SUBMITTED REVIEW APPROVED REJECTED ALLOCATED COMPLETED",
  action: "CREATE UPDATE DELETE LOGIN LOGOUT",
};
const links = {
  employeeID: ["employees", "employeeCode"],
  employeeId: ["employees", "employeeCode"],
  requestedByEmployeeId: ["employees", "employeeCode"],
  projectId: ["projects", "projectCode"],
  roleId: ["roles", "roleName"],
  skillId: ["skills", "skillName"],
};
const transitions = {
  DRAFT: ["submit"],
  SUBMITTED: ["review"],
  REVIEW: ["approve", "reject"],
  APPROVED: ["allocate"],
  ALLOCATED: ["complete"],
};
let user = JSON.parse(sessionStorage.getItem("erasm") || "null"),
  page,
  revision = 0,
  rows = [],
  filtered = [],
  filters = {},
  report,
  offset,
  sortKey,
  descending,
  toastTimer;
const admin = () => user.role === "ADMIN",
  staff = () =>
    ["ADMIN", "RESOURCE_MANAGER", "DELIVERY_MANAGER"].includes(user.role);
const employee = () => user.role === "EMPLOYEE";
const mine = () =>
  page === "timesheets" ||
  (employee() && [prof, "certifications", "allocations"].includes(page));
function allowed(k, op = "read") {
  if (k === "timesheets") return true;
  if (k === "me") return op === "read" || op === "edit";
  if (user.role === "AUDITOR")
    return op === "read" && [audit, "reports", "dashboard"].includes(k);
  if (employee() && [prof, "certifications"].includes(k))
    return op !== "delete";
  if (employee() && k === "allocations") return op === "read";
  if (admin()) return true;
  if (op === "read") {
    if (k === audit) return false;
    if (["roles", "users"].includes(k)) return false;
    return (
      staff() ||
      (user.role === "EMPLOYEE" &&
        ["skills", prof, "certifications"].includes(k))
    );
  }
  if (op === "delete") return false;
  if (k === "projects") return user.role === "DELIVERY_MANAGER";
  if (k === "allocations") return user.role === "RESOURCE_MANAGER";
  if (k === req)
    return (
      user.role === (op === "create" ? "DELIVERY_MANAGER" : "RESOURCE_MANAGER")
    );
  return false;
}
function toast(msg) {
  clearTimeout(toastTimer);
  $("#toast").textContent = msg;
  $("#toast").hidden = false;
  toastTimer = setTimeout(() => ($("#toast").hidden = true), 3600);
}
function logout() {
  sessionStorage.removeItem("erasm");
  user = null;
  revision++;
  rows = filtered = [];
  modal.close();
  modal.replaceChildren();
  record = null;
  location.hash = "";
  auth();
}
async function api(path, method = "GET", body) {
  const who = user;
  if (who && who.expiresAt <= Date.now()) {
    logout();
    toast("Your session expired. Sign in again.");
    throw Error("Session expired");
  }
  const res = await fetch("/" + path, {
    method,
    cache: "no-store",
    headers: {
      ...(body && { "Content-Type": "application/json" }),
      ...(who && { Authorization: "Bearer " + who.token }),
    },
    body: JSON.stringify(body),
  });
  const raw = await res.text();
  let data;
  try {
    data = JSON.parse(raw);
  } catch {}
  if (!res.ok) {
    if (who && who === user && res.status === 401) {
      logout();
      toast("Your session expired. Please sign in again.");
    }
    throw Error(
      path === "auth/login"
        ? "Sign-in failed. Check your username and password."
        : res.status === 403
          ? "Access denied. Check your role or sign in again."
          : data?.message ||
            data?.error ||
            "Request failed (" + res.status + "). Please retry.",
    );
  }
  if (raw && data === undefined)
    throw Error("Unexpected response from the server.");
  return data;
}
function auth(register = false) {
  document.title = (register ? "Register" : "Sign in") + " · ERASM";
  app.innerHTML = `<main class="login"><section class="hero">${brand}<div><h1>Resource planning,<br><em>simplified.</em></h1><p>Manage people, skills and project allocations in one workspace.</p></div><img src="/workspace.svg" alt=""></section>
 <section class="auth">${brand}<form id="auth"><h2>${register ? "Create account" : "Welcome back"}</h2><p>${register ? "Your employee ID will be generated automatically." : "Sign in to your ERASM workspace."}</p>
 ${register ? '<div class="formgrid"><label>First name<input name="firstName" autocomplete="given-name" maxlength="50" required></label><label>Last name<input name="lastName" autocomplete="family-name" maxlength="50" required></label></div>' : ""}
 <label>Username<span class="input">${icon("users")}<input required name="username" autocomplete="username" placeholder="Enter your username" ${register ? 'minlength="4" maxlength="50"' : ""}></span></label>
 ${register ? '<label>Work email<input type="email" name="email" autocomplete="email" maxlength="100" required></label><label>Phone<input type="tel" name="phone" autocomplete="tel-national" pattern="[0-9]{10}" maxlength="10" placeholder="10-digit phone number" required></label>' : ""}
 <label>Password<span class="input">${icon("lock")}<input type="password" required name="password" placeholder="${register ? "At least 8 characters" : "Enter your password"}" ${register ? 'minlength="8"' : ""} autocomplete="${register ? "new" : "current"}-password"><button type="button" data-action="eye" aria-label="Show password">${icon("eye")}</button></span></label>
 <div class="error" role="alert"></div><button class="primary">${register ? "Create account" : "Sign in"} ${icon("arrow")}</button>
 <footer>${register ? "Already registered?" : "New to ERASM?"} <button type="button" class="link" data-action="${register ? "login" : "register"}">${register ? "Sign in" : "Create account"}</button></footer></form></section></main>`;
  const form = $("#auth");
  if (register)
    api("auth/setup")
      .then((available) => {
        if (available && form.isConnected)
          form
            .querySelector(".error")
            .insertAdjacentHTML(
              "beforebegin",
              `<details class="setup"><summary>Set up the first administrator</summary><label>Private setup key<input type="password" autocomplete="off" name="setupKey"></label><small>Leave this blank for a standard employee account.</small></details>`,
            );
      })
      .catch(() => {});
  $("#auth").onsubmit = (e) =>
    submit(e, async (data) => {
      if (register) {
        const created = await api("auth/register", "POST", data);
        auth();
        $("#auth [name=username]").value = data.username;
        const notice = document.createElement("p");
        notice.setAttribute("role", "status");
        notice.textContent =
          human(created.role) +
          " account created. Your employee ID is " +
          created.employeeId +
          ". Sign in with your username and password.";
        document.querySelector("#auth p").replaceWith(notice);
      } else {
        user = await api("auth/login", "POST", data);
        // The token expiry is a UI hint. Spring validates the token on every request.
        const payload = user.token
          .split(".")[1]
          .replaceAll("-", "+")
          .replaceAll("_", "/");
        user.expiresAt = JSON.parse(atob(payload)).exp * 1000;
        sessionStorage.setItem("erasm", JSON.stringify(user));
        route();
      }
    });
}
async function submit(e, fn) {
  e.preventDefault();
  const form = e.currentTarget,
    button = e.submitter,
    error = form.querySelector(".error");
  if (button.disabled) return;
  button.disabled = true;
  error.textContent = "";
  try {
    const data = {};
    for (const [k, v] of new FormData(form)) {
      const el = form.elements.namedItem(k);
      data[k] =
        v === ""
          ? null
          : el.type === "number" || links[k]
            ? Number(v)
            : el.type === "password"
              ? v
              : v.trim();
      if (v && data[k] === "") throw Error(label(k) + " cannot be blank.");
    }
    await fn(data);
  } catch (err) {
    error.textContent = err.message;
  } finally {
    button.disabled = false;
  }
}
const anchor = (k, text = names[k]) => `<a href="#${k}">${text}</a>`;
const button = (action, text, cls = "") =>
  `<button type="button" class="${cls}" data-action="${action}">${text}</button>`;
const localDay = (d = new Date()) =>
  new Date(d.getTime() - d.getTimezoneOffset() * 60000)
    .toISOString()
    .slice(0, 10);
const monthStart = () => localDay().slice(0, 8) + "01";
const ranged = () =>
  page === "reports" && ["hours", "availability"].includes(report);
const reports = {
  hours: "Logged hours",
  availability: "Availability",
  bench: "Bench",
  skills: "Skill inventory",
  projects: "Project summary",
  [req]: "Resource requests",
  project: "Project allocations",
  utilization: "Employee utilization",
};
function route() {
  if (!user) return auth();
  window.scrollTo(0, 0);
  modal.close();
  if (user.expiresAt <= Date.now()) return logout();
  const visible = Object.keys(names).filter((k) => allowed(k));
  page = location.hash.slice(1);
  const hoursLink = page === "reports/hours" && visible.includes("reports");
  if (hoursLink) page = "reports";
  if (!visible.includes(page))
    page = employee() ? "me" : user.role === "AUDITOR" ? audit : "dashboard";
  report = hoursLink ? "hours" : "bench";
  filters = {};
  sortKey = null;
  names[prof] = employee() ? "My skills" : "Employee skills";
  names.allocations = employee() ? "My assignments" : "Allocations";
  document.title = names[page] + " · ERASM";
  const groups = {
    Workspace: [
      "me",
      "timesheets",
      "dashboard",
      "projects",
      req,
      "allocations",
      "reports",
    ],
    People: ["employees", "skills", prof, "certifications"],
    Administration: ["users", "roles", audit],
  };
  app.innerHTML = `<aside>${brand}<nav>${Object.entries(groups)
    .map(([title, list]) => {
      const items = list.filter((k) => visible.includes(k));
      return items.length
        ? `<h4>${title}</h4>${items.map((k) => `<a href="#${k}" class="${page === k ? "active" : ""}">${icon(k)}${names[k]}</a>`).join("")}`
        : "";
    })
    .join(
      "",
    )}</nav><div class="account"><b>${esc(user.username[0].toUpperCase())}</b><div>${esc(user.username)}<small>${human(user.role)}</small></div><button data-action="logout" title="Sign out" aria-label="Sign out">${icon("logout")}</button></div></aside><div class="shade" data-action="menu"></div>
 <main class="desk"><header>${button("menu", icon("menu") + " Menu", "mobile")}<div><small>ERASM &nbsp; / &nbsp; ${names[page]}</small><h1>${page === "dashboard" ? "Workforce overview" : names[page]}</h1></div>
 ${page === "dashboard" ? (user.role === "AUDITOR" ? anchor("reports", "View reports") : anchor(user.role === "DELIVERY_MANAGER" ? req : "allocations", (user.role === "DELIVERY_MANAGER" ? "Resource requests " : "Manage allocations ") + icon("arrow"))) : fields[page] && allowed(page, "create") ? button("add", icon("plus") + " Add " + names[page].toLowerCase().slice(0, -1), "primary") : ""}</header><div id="controls"></div><div id="view"></div></main>`;
  const auto = page === "allocations" ? pendingRequest : null;
  pendingRequest = null;
  loadPage(true).then(() => {
    if (auto && page === "allocations" && user)
      editor("add", auto).catch((e) => toast(e.message));
  });
}
function select(name, title, options, value = "") {
  return `<select name="${name}" aria-label="${esc(title)}"><option value="">${esc(title)}</option>${options.map(([v, t]) => `<option value="${esc(v)}" ${String(v) === String(value) ? "selected" : ""}>${esc(t)}</option>`).join("")}</select>`;
}
function optionPairs(k, list) {
  return list.map((r) => [
    r.id,
    k === "employees"
      ? `${r.firstName} ${r.lastName} · ${r.employeeCode}`
      : k === "projects"
        ? r.projectName + " · " + r.projectCode
        : r.skillName || human(r.roleName),
  ]);
}
async function controls() {
  if (mine()) return "";
  const specs = {
    employees: ["name", "department", "role"],
    projects: ["name", "status"],
    [prof]: ["employee", "skill"],
    certifications: ["name", "employee", "expired"],
    [req]: ["project", "status", "employee"],
    allocations: ["project", "employee"],
    [audit]: ["action", "entity"],
    reports:
      report === "utilization"
        ? ["employee"]
        : report === "project"
          ? ["project"]
          : [],
  };
  const tabs =
    page === "reports"
      ? `<div class="tabs">${Object.entries(reports)
          .map(([key, title]) =>
            button("tab-" + key, title, report === key ? "active" : ""),
          )
          .join("")}</div>`
      : "";
  if (ranged()) {
    const start =
      filters.start || (report === "hours" ? monthStart() : localDay());
    const end = filters.end || localDay();
    return (
      tabs +
      `<form id="filters"><label>From<input type="date" required name="start" value="${esc(start)}"></label><label>Through<input type="date" required name="end" value="${esc(end)}"></label><button class="primary">Apply</button>${button("reset", "Reset", "link")}</form><p class="reporthelp">${report === "availability" ? "Available capacity is the minimum free percentage across the selected dates." : "Percentages use each employee’s total recorded hours for this period."}</p>`
    );
  }
  const inputs = await Promise.all(
    (specs[page] || []).map(async (k) => {
      if (k === "role" && !admin()) {
        // Managers can read employee roles but cannot list role IDs.
        return select(
          "roleName",
          "Any role",
          words(enums.roleName).map((v) => [v, human(v)]),
          filters.roleName,
        );
      }

      if (["employee", "skill", "project", "role"].includes(k)) {
        const endpoint = k + "s";
        return select(
          k,
          "Select " + k,
          optionPairs(
            endpoint,
            await api(
              page === "reports" ? "dashboard/" + k + "-options" : endpoint,
            ),
          ),
          filters[k],
        );
      }
      if (k === "expired")
        return select(k, "All dates", [[1, "Expired"]], filters[k]);
      if (k === "status" || k === "action")
        return select(
          k,
          "Any " + k,
          words(enums[page === req ? "requestStatus" : k]).map((v) => [
            v,
            human(v),
          ]),
          filters[k],
        );
      return `<input name="${k}" placeholder="${k === "name" ? "Search by name" : k === "entity" ? "Entity name" : "Department"}" value="${esc(filters[k])}" aria-label="${k}">`;
    }),
  );
  return (
    tabs +
    (inputs.length
      ? `<form id="filters">${inputs.join("")}<button class="primary">Apply</button>${button("reset", "Reset", "link")}</form>`
      : "")
  );
}
function listPath() {
  if (ranged())
    return (
      "dashboard/" +
      report +
      "?" +
      new URLSearchParams(new FormData($("#filters")))
    );
  if (mine()) return "me/" + page;
  const f = filters;
  if (page === "reports")
    return (
      "dashboard/" +
      report +
      (f.employee || f.project ? "/" + (f.employee || f.project) : "")
    );
  if (f.project && f.status)
    return page + "/project/" + f.project + "/status/" + f.status;
  if (f.expired) return page + "/expired";
  if (f.name) return page + "/search?name=" + encodeURIComponent(f.name);
  for (const [k, v] of Object.entries(f))
    if (v && k !== "roleName")
      return page + "/" + k + "/" + encodeURIComponent(v);
  return page;
}
async function loadPage(build = false) {
  const ticket = ++revision;
  offset = 0;
  $("#view").innerHTML = '<p role="status">Loading…</p>';
  try {
    if (page === "dashboard") return await overview(ticket);
    if (page === "me") {
      const profile = await api("me");
      if (ticket !== revision) return;
      record = profile;
      const keys = words(
        "id employeeCode email phone department designation experience joiningDate roleName",
      );
      $("#view").innerHTML =
        `<article class="profile"><h3>${esc(profile.firstName)} ${esc(profile.lastName)} ${button("edit", "Edit profile", "primary")}</h3>
        <dl>${keys.map((k) => `<div><dt>${k === "id" ? "Employee ID" : label(k)}</dt><dd>${cell(k, profile)}</dd></div>`).join("")}</dl>
        <div class="actions">${button("password", "Change password")}</div></article>`;
      return;
    }
    if (build) {
      const html = await controls();
      if (ticket !== revision) return;
      $("#controls").innerHTML = html;
      if ($("#filters"))
        $("#filters").onsubmit = (e) => {
          e.preventDefault();
          filters = Object.fromEntries(
            [...new FormData(e.target)].map(([k, v]) => [k, v.trim()]),
          );
          loadPage();
        };
    }
    if (
      page === "reports" &&
      ["project", "utilization"].includes(report) &&
      !filters.employee &&
      !filters.project
    ) {
      $("#view").innerHTML =
        "<article>Select " +
        (report === "project" ? "a project" : "an employee") +
        " and choose Apply to view this report.</article>";
      return;
    }
    const result = await api(listPath());
    if (ticket !== revision) return;
    if (page === "reports" && report === "utilization") {
      const employee = $("#filters select").querySelector(
        `option[value="${filters.employee}"]`,
      ).text;
      rows = [{ employeeName: employee, allocationPercentage: result }];
    } else rows = result;
    // The API accepts one lookup at a time except project + status.
    // Intersect additional server results by record ID.
    if (page !== "reports" && !mine()) {
      const path = listPath();
      for (const [k, v] of Object.entries(filters)) {
        if (!v) continue;
        if (k === "roleName") {
          rows = rows.filter((r) => r.roleName === v);
          continue;
        }
        const suffix =
          k === "expired"
            ? "/expired"
            : k === "name"
              ? "/search?name=" + encodeURIComponent(v)
              : "/" + k + "/" + encodeURIComponent(v);
        if (path.includes(suffix)) continue;
        const ids = new Set((await api(page + suffix)).map((r) => r.id));
        if (ticket !== revision) return;
        rows = rows.filter((r) => ids.has(r.id));
      }
    }
    $("#view").innerHTML =
      `<article class="records"><div class="bar"><input id="search" type="search" placeholder="Filter these records…" aria-label="Filter these records"><span id="count"></span>${button("csv", icon("download") + " CSV")}</div><div id="grid"></div></article>`;
    $("#search").oninput = () => {
      offset = 0;
      renderTable();
    };
    renderTable();
  } catch (err) {
    if (ticket === revision)
      $("#view").innerHTML =
        `<article role="alert">${esc(err.message)} ${button("retry", "Retry")}</article>`;
  }
}
function cell(k, r) {
  let v = r[k];
  if (k === "additionalSkills")
    return v?.map((x) => esc(lineLabel(x))).join("<br>") || "—";
  if (k === "skillName" && r.additionalSkills?.length)
    return [r, ...r.additionalSkills].map((l) => esc(l.skillName)).join(", ");
  if (k.endsWith("Percentage") && v != null) return esc(v) + "%";
  if (k === "fullName") return esc(r.firstName + " " + r.lastName);
  if (k === "employees") return `<div class="members">${esc(v || "—")}</div>`;
  if (v == null) return "—";
  if (
    [
      "action",
      "status",
      "priority",
      "skillLevel",
      "roleName",
      "enabled",
    ].includes(k)
  )
    return `<span class="badge ${esc(v)}">${typeof v === "boolean" ? (v ? "Enabled" : "Disabled") : human(esc(v))}</span>`;

  if (k === "certificateUrl" && /^https?:\/\//i.test(v))
    return `<a href="${esc(v)}" target="_blank" rel="noopener noreferrer">${esc(v)}</a>`;
  if (k.endsWith("Date"))
    return new Date(v + "T00:00:00").toLocaleDateString("en-GB", {
      dateStyle: "medium",
    });
  if (k.endsWith("At") || k === "actionTime")
    return new Date(v).toLocaleString();
  return esc(v);
}
function renderTable() {
  const q = $("#search").value.toLowerCase();
  filtered = rows.filter((r) =>
    Object.values(r).join(" ").toLowerCase().includes(q),
  );
  if (sortKey)
    filtered.sort(
      (a, b) =>
        String(a[sortKey] ?? "").localeCompare(
          String(b[sortKey] ?? ""),
          undefined,
          { numeric: true },
        ) * (descending ? -1 : 1),
    );
  $("#count").textContent =
    filtered.length + " record" + (filtered.length === 1 ? "" : "s");
  const keys = columns[page]
    ? words(columns[page])
    : Object.keys(rows[0] || {});
  const details = page !== "reports";
  $("#grid").innerHTML = filtered.length
    ? `<div class="scroll"><table><thead><tr>${keys.map((k) => `<th>${button("sort-" + k, (k === "fullName" ? "Name" : label(k)) + (k === sortKey ? (descending ? " ↓" : " ↑") : ""), "plain")}</th>`).join("")}${details ? "<th></th>" : ""}</tr></thead><tbody>${filtered
        .slice(offset, offset + 12)
        .map(
          (r) =>
            `<tr>${keys.map((k) => `<td>${cell(k, r)}</td>`).join("")}${details ? `<td>${button("view-" + r.id, "View", "link")}</td>` : ""}</tr>`,
        )
        .join("")}</tbody></table></div>
 <footer>${offset ? button("prev", "Previous") : ""} ${offset + 1}–${Math.min(offset + 12, filtered.length)} of ${filtered.length} ${offset + 12 < filtered.length ? button("next", "Next") : ""}</footer>`
    : '<p class="empty">No matching records.</p>';
}
function exportCSV() {
  if (!filtered.length) return toast("No records to export.");
  const keys = Object.keys(filtered[0]);
  const quote = (v) =>
    '"' +
    String(v ?? "")
      .replace(/^\s*[=+\-@\t\r]/, "'$&")
      .replaceAll('"', '""') +
    '"';
  const csv = [keys.map(label), ...filtered.map((r) => keys.map((k) => r[k]))]
    .map((line) =>
      line
        .map((v) => quote(Array.isArray(v) ? v.map(lineLabel).join("; ") : v))
        .join(","),
    )
    .join("\r\n");
  const a = document.createElement("a");
  a.href = URL.createObjectURL(new Blob(["\uFEFF", csv], { type: "text/csv" }));
  a.download = (page === "reports" ? report : page) + ".csv";
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 1000);
}
async function overview(ticket) {
  const [d, projects, skills, requests, logged] = await Promise.all(
    [
      "dashboard",
      "dashboard/projects",
      "dashboard/skills",
      "dashboard/resource-requests",
      "dashboard/hours?start=" + monthStart() + "&end=" + localDay(),
    ].map((k) => api(k)),
  );
  if (ticket !== revision) return;
  const pct = +d.utilizationPercentage.toFixed(1);
  const cards = [
    ["employees", "Total employees", d.totalEmployees],
    ["allocations", "Allocated", d.allocatedEmployees],
    ["reports", "On bench", d.benchEmployees],
    [
      "projects",
      "Active projects",
      projects.filter((p) => p.status === "ACTIVE").length,
    ],
  ];
  const top = skills
    .sort((a, b) => b.employeeCount - a.employeeCount)
    .slice(0, 5);
  $("#view").innerHTML =
    `<div class="stats">${cards.map(([k, t, n]) => anchor(allowed(k) ? k : "reports", `<i>${icon(k)}</i><div>${t}<strong>${n}</strong></div>`)).join("")}</div>
 <div class="charts"><article><h3>Planned utilization ${button("hours", "Calculate from hours", "link")}</h3><div class="ring" style="--pct:${pct}%"><div><strong>${pct}%</strong>Allocated</div></div>
 <div class="legend">Allocated <b>${pct}%</b> Available <b>${+d.benchPercentage.toFixed(1)}%</b></div></article>
 <article><h3>Top skills ${anchor(user.role === "AUDITOR" ? "reports" : prof, "View report →")}</h3><p>Employees per skill</p>${top.map((r) => `<div class="skill">${esc(r.skillName)}<b>${r.employeeCount}</b><progress value="${r.employeeCount}" max="${top[0].employeeCount || 1}"></progress></div>`).join("") || "<p>No skills recorded yet.</p>"}</article></div>
 <article class="logged"><h3>Hours this month ${button("openhours", "See breakdown →", "link")}</h3>${hoursSummary(logged)}</article>
 <article><h3>Recent resource requests ${anchor(user.role === "AUDITOR" ? "reports" : req, "View all →")}</h3>${
   requests.length
     ? `<div class="scroll"><table><thead><tr><th>Project</th><th>Role</th><th>People</th><th>Priority</th><th>Status</th></tr></thead><tbody>${requests
         .reverse()
         .sort((a, b) =>
           (b.requestedDate || "").localeCompare(a.requestedDate || ""),
         )
         .slice(0, 5)
         .map(
           (r) =>
             `<tr>${words(
               "projectName requestedRole numberOfResources priority status",
             )
               .map((k) => `<td>${cell(k, r)}</td>`)
               .join("")}</tr>`,
         )
         .join("")}</tbody></table></div>`
     : "<p>No requests yet.</p>"
 }</article>`;
}
let record;
function dialog(title, html) {
  modal.innerHTML = `<h3>${esc(title)}<button data-action="close" aria-label="Close">${icon("close")}</button></h3>${html}`;
  if (!modal.open) modal.showModal();
  modal.scrollTop = 0;
}
async function detail(id) {
  const ticket = revision;
  const r = mine()
    ? rows.find((x) => String(x.id) === id)
    : await api(page + "/" + id);
  if (ticket !== revision) return;
  record = r;
  const canEdit = allowed(page, "edit");
  let actions = [];
  if (
    canEdit &&
    (page !== req || r.status === "DRAFT") &&
    (page !== "allocations" || r.status === "ACTIVE")
  )
    actions.push("edit");
  if (
    page === req &&
    user.role === "DELIVERY_MANAGER" &&
    r.status === "DRAFT" &&
    r.requestedByEmployeeId === user.employeeId
  )
    actions.push("submit");
  if (page === "users" && r.username === user.username)
    actions.push("password");
  if (
    page === req &&
    r.status === "APPROVED" &&
    allowed("allocations", "create")
  )
    actions.unshift("assign");
  if (canEdit && page === req) actions.push(...(transitions[r.status] || []));
  if (canEdit && page === "allocations" && r.status === "ACTIVE")
    actions.push("reallocate", "release");
  if (
    allowed(page, "delete") &&
    !(page === "users" && r.username === user.username)
  )
    actions.push("delete");
  const titles = {
    password: "Change password",
    allocate: "Mark allocated",
    review: "Start review",
  };
  dialog(
    (page === prof && employee() ? "Skill" : names[page].slice(0, -1)) +
      " #" +
      id,
    `<dl>${Object.keys(r)
      .map((k) => `<div><dt>${label(k)}</dt><dd>${cell(k, r)}</dd></div>`)
      .join("")}</dl>
 ${page === req && r.status === "APPROVED" ? "<p>Choose Assign to link a qualified employee to each position. Only assignments covering today count toward fulfillment.</p>" : ""}
 <div class="actions">${actions.map((a) => button(a, titles[a] || human(a), ["delete", "reject"].includes(a) ? "danger" : a === "edit" ? "" : "primary")).join("")}</div>`,
  );
}
const extra = {
  phone:
    'maxlength="10" pattern="[0-9]{10}" title="Enter a 10-digit phone number"',
  employeeCode: 'maxlength="20"',
  projectCode: 'maxlength="20"',
  numberOfResources: 'min="1"',
  allocationPercentage: 'min="1" max="100"',
  budget: 'min="0.01" step="0.01"',
  newPassword: 'minlength="8"',
  password: 'minlength="8"',
};
async function control(k, r) {
  let input;
  if (k.endsWith("Hours"))
    return `<label>${label(k)}<input type="number" step="0.01" min="${k === "totalHours" ? "0.01" : "0"}" max="24" name="${k}" required value="${esc(r[k] ?? (k === "totalHours" ? 8 : 0))}"></label>`;
  if (k === "workDate")
    return `<label>Work date<input type="date" required name="workDate" max="${localDay()}" value="${esc(r[k] || localDay())}"></label>`;
  const optional =
    (page === "users" && k === "password" && !!r.id) ||
    ["certificateNumber", "certificateUrl", "expiryDate"].includes(k);
  if (mine() && k === "employeeId") return "";
  if (
    k === "requestedByEmployeeId" &&
    user.role === "DELIVERY_MANAGER" &&
    !r.id
  ) {
    return `<input type="hidden" name="${k}" value="${user.employeeId}">`;
  }
  if (links[k]) {
    const [endpoint, key] = links[k],
      items = await api(endpoint);
    const code =
      k === "requestedByEmployeeId" ? r.requestedByEmployeeCode : r[key];
    const value =
      items.find((x) => x[key] === code)?.id ??
      (!r.id && k === "requestedByEmployeeId" ? user.employeeId : "");
    input = select(
      k,
      items.length
        ? "Select " + label(k).toLowerCase()
        : "No " + names[endpoint].toLowerCase() + " available",
      optionPairs(endpoint, items),
      value,
    );
  } else if (enums[k])
    input = select(
      k,
      "Select " + label(k).toLowerCase(),
      words(enums[k]).map((v) => [v, human(v)]),
      r[k],
    );
  else {
    const type = k.endsWith("Date")
      ? "date"
      : /password/i.test(k)
        ? "password"
        : /experience|budget|percentage|numberOfResources/i.test(k)
          ? "number"
          : { email: "email", certificateUrl: "url", phone: "tel" }[k] ||
            "text";
    input = `<input type="${type}" name="${k}" value="${esc(r[k])}" ${extra[k] || (/experience/i.test(k) ? 'min="0" step="any"' : "")} ${type === "password" ? 'autocomplete="' + (k === "currentPassword" ? "current" : "new") + '-password"' : ""}>`;
  }
  return `<label>${label(k)}${optional ? " (optional)" : ""}${optional ? input : input.replace(/^<(select|input)/, "<$1 required")}</label>`;
}
let pendingRequest = null;
function hoursSummary(entries) {
  const sum = (k) => entries.reduce((n, x) => n + Number(x[k]), 0);
  const total = sum("totalHours");
  if (!total) return "<p>No one has logged hours yet this month.</p>";
  return `<div class="hourstats"><div>Total hours<strong>${+total.toFixed(2)}</strong></div>${["billableHours", "benchHours"].map((k) => `<div>${label(k)} · ${+sum(k).toFixed(2)}<strong>${((100 * sum(k)) / total).toFixed(1)}%</strong></div>`).join("")}</div>`;
}
function lineLabel(line) {
  return `${line.skillName} · ${line.requestedRole} · ${line.experienceRequired}y+ × ${line.numberOfResources}`;
}
function additionalEditor(r) {
  const form = $("#edit"),
    area = $("#extra"),
    choices = [...form.elements.skillId.options]
      .slice(1)
      .map((o) => [o.value, o.text]);
  function add(line = {}) {
    const row = document.createElement("fieldset");
    row.className = "requirement";
    row.innerHTML = `<legend>Additional skill</legend><div class="formgrid"><label>Skill ${select("", "Select skill", choices, line.skillId).replace("<select", "<select required")}</label>
  <label>Requested role<input required maxlength="100" value="${esc(line.requestedRole)}"></label>
  <label>Experience (years)<input type="number" min="0" step="any" required value="${esc(line.experienceRequired ?? 0)}"></label>
  <label>People needed<input type="number" min="1" max="100000" required value="${esc(line.numberOfResources ?? 1)}"></label></div>
  <button type="button" class="link danger">Remove skill</button>`;
    row.querySelector("button").onclick = () => row.remove();
    area.append(row);
  }
  (r.additionalSkills || []).forEach(add);
  $("#another").onclick = () => add();
}
function readExtra() {
  return [...document.querySelectorAll("#extra fieldset")].map((row) => {
    const [skill, role, years, count] = row.querySelectorAll("select,input");
    return {
      skillId: Number(skill.value),
      requestedRole: role.value.trim(),
      experienceRequired: Number(years.value),
      numberOfResources: Number(count.value),
    };
  });
}
function staffingEditor(requests, r, initial) {
  const form = $("#edit"),
    choices = $("#staffing"),
    project = form.elements.projectId,
    role = form.elements.projectRole;
  const options = requests.filter((x) =>
    ["APPROVED", "ALLOCATED"].includes(x.status),
  );
  choices.innerHTML = `<label>Resource request ${select(
    "requestId",
    "Standalone allocation",
    options.map((x) => [
      x.id,
      "#" + x.id + " · " + x.projectName + " · " + x.requestedRole,
    ]),
    initial || r.requestId,
  )}</label><div id="position"></div>`;
  const pick = form.elements.requestId;
  if (r.requestId && !options.some((x) => x.id === r.requestId)) {
    const saved = requests.find((x) => x.id === r.requestId);
    if (saved)
      choices.insertAdjacentHTML(
        "beforeend",
        "<p>This request has closed. Saving will move the assignment to standalone staffing or another request.</p>",
      );
  }
  function choose() {
    const request = options.find((x) => x.id === Number(pick.value));
    project.style.pointerEvents = request ? "none" : "";
    project.tabIndex = request ? -1 : 0;
    role.readOnly = !!request;
    if (!request) {
      $("#position").innerHTML = "";
      return;
    }
    project.value = request.projectId;
    const lines = [request, ...request.additionalSkills];
    $("#position").innerHTML = `<label>Requested position ${select(
      "skillId",
      "Select position",
      lines.map((x) => [x.skillId, lineLabel(x)]),
      r.requestId === request.id ? r.skillId : request.skillId,
    ).replace("<select", "<select required")}</label>`;
    const skill = form.elements.skillId;
    skill.onchange = () =>
      (role.value =
        lines.find((x) => x.skillId === Number(skill.value))?.requestedRole ||
        "");
    skill.onchange();
  }
  pick.onchange = choose;
  choose();
  project.onchange = () => {
    if (pick.value) choose();
  };
}
async function editor(action, initial = null) {
  const ticket = revision,
    r = action === "add" ? {} : record;
  const inputs = await Promise.all(
    words(fields[action === "password" ? "password" : page]).map((k) =>
      control(k, r),
    ),
  );
  if (ticket !== revision) return;
  const staffing = page === "allocations" ? await api(req) : null;
  if (ticket !== revision) return;
  const title =
    action === "password"
      ? "Change password"
      : page === "me"
        ? "Edit profile"
        : human(action) + " " + names[page].toLowerCase().slice(0, -1);
  dialog(
    title,
    `<form id="edit">${staffing ? '<div class="formgrid" id="staffing"></div>' : ""}${page === "users" && action === "edit" ? "<p>Leave the password blank to keep it unchanged.</p>" : ""}<div class="formgrid">${inputs.join("")}</div>${page === req ? '<div id="extra"></div><button id="another" type="button" class="link">+ Add another skill</button>' : ""}<div class="error" role="alert"></div><div class="actions">${button("close", "Cancel")}<button class="primary">Save</button></div></form>`,
  );
  if (page === req) additionalEditor(r);
  if (staffing) staffingEditor(staffing, r, initial);
  $("#edit").onsubmit = (e) =>
    submit(e, async (data) => {
      if (page === req) data.additionalSkills = readExtra();
      if (data.requestId) data.requestId = Number(data.requestId);
      if (
        data.startDate > data.endDate ||
        (data.expiryDate && data.issueDate > data.expiryDate)
      )
        throw Error("The end date cannot precede the start date.");
      const suffix =
        action === "password"
          ? "/change-password"
          : action === "reallocate"
            ? "/reallocate"
            : "";
      await mutate(
        page === "me" ? suffix : r.id ? "/" + r.id + suffix : "",
        r.id ? "PUT" : "POST",
        data,
      );
    });
}
async function mutate(suffix, method, data) {
  const ticket = revision;
  const ownPassword =
    suffix.endsWith("/change-password") &&
    (page === "me" || record?.username === user.username);
  const ownUser =
    page === "users" && record?.username === user.username && method !== "POST";
  await api((mine() ? "me/" : "") + page + suffix, method, data);
  if (ownPassword || ownUser) {
    logout();
    toast("Account updated. Sign in again.");
    return;
  }
  if (ticket !== revision) return;
  modal.close();
  toast(method === "DELETE" ? "Record deleted" : "Changes saved");
  loadPage(true);
}
function confirmAction(action) {
  const remove = action === "delete";
  dialog(
    human(action) +
      " " +
      names[page].toLowerCase().slice(0, -1) +
      " #" +
      record.id +
      "?",
    `<form id="confirm"><p>${remove ? "This permanently deletes the record." : action === "allocate" ? "Only the request status will change. Confirm that staffing is complete." : "This will update the current status."}</p><div class="error" role="alert"></div><div class="actions">${button("close", "Cancel")}<button class="${remove || action === "reject" ? "danger" : "primary"}">${human(action)}</button></div></form>`,
  );
  $("#confirm").onsubmit = (e) =>
    submit(e, () =>
      mutate(
        "/" + record.id + (remove ? "" : "/" + action),
        remove ? "DELETE" : "PUT",
      ),
    );
}
document.addEventListener("click", async (e) => {
  if (e.target.closest("nav a")) $("aside").classList.remove("open");
  const target = e.target.closest("[data-action]");
  if (!target) return;
  const [action, key] = target.dataset.action.split(/-(.*)/);
  try {
    switch (action) {
      case "register":
      case "login":
        return auth(action === "register");
      case "openhours":
        location.hash = "reports/hours";
        return;
      case "hours":
        dialog(
          "Utilization by hours",
          `<p>Enter hours from the same reporting period. These figures stay in this window.</p>
          <form id="hours"><div class="formgrid">
          ${["Total", "Billable", "Bench"].map((name) => `<label>${name} hours<input name="${name}" type="number" step="any" min="0" required></label>`).join("")}
          </div><div class="error" role="alert"></div>
          <div class="actions"><output aria-live="polite"></output><button class="primary">Calculate</button></div></form>`,
        );
        $("#hours").onsubmit = (e) =>
          submit(e, ({ Total, Billable, Bench }) => {
            $("#hours output").textContent = "";
            if (Total <= 0 || Billable + Bench > Total + 1e-8)
              throw Error(
                "Total hours must be positive and cover all billable and bench hours.",
              );
            $("#hours output").textContent =
              `Billable ${((100 * Billable) / Total).toFixed(2)}% · Bench ${((100 * Bench) / Total).toFixed(2)}%`;
          });
        return;
      case "eye": {
        const el = $("#auth [name=password]");
        el.type = el.type === "password" ? "text" : "password";
        target.setAttribute(
          "aria-label",
          el.type === "password" ? "Show password" : "Hide password",
        );
        return;
      }
      case "menu":
        return $("aside").classList.toggle("open");
      case "logout":
        try {
          await api("auth/logout", "POST");
        } catch {
          toast("Signed out locally. The server could not confirm logout.");
        } finally {
          logout();
        }
        return;
      case "retry":
        return loadPage(true);
      case "tab":
        report = key;
        sortKey = null;
        filters = {};
        return loadPage(true);
      case "reset":
        filters = {};
        return loadPage(true);
      case "sort":
        const field = key === "fullName" ? "firstName" : key;
        descending = field === sortKey ? !descending : false;
        sortKey = field;
        offset = 0;
        return renderTable();
      case "next":
      case "prev":
        offset += action === "next" ? 12 : -12;
        return renderTable();
      case "csv":
        return exportCSV();
      case "close":
        return modal.close();
      case "view":
        await detail(key);
        break;
      case "assign":
        pendingRequest = record.id;
        modal.close();
        location.hash = "allocations";
        return;
      case "edit":
      case "add":
      case "password":
      case "reallocate":
        await editor(action);
        break;
      default:
        if (
          [
            "submit",
            "review",
            "approve",
            "reject",
            "allocate",
            "complete",
            "delete",
            "release",
          ].includes(action)
        )
          confirmAction(action);
    }
  } catch (err) {
    if (modal.open) modal.close();
    toast(err.message);
  }
});
window.addEventListener("hashchange", route);
route();
