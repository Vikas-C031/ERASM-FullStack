package com.erasm.service;

import com.erasm.entity.Allocation;
import com.erasm.entity.Project;
import com.erasm.enums.AllocationStatus;
import com.erasm.exception.AllocationException;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;

class AllocationServiceTest {
    private final LocalDate start = LocalDate.of(2026, 1, 1);

    private Allocation job(long id, int from, int through, int percent) {
        var p = new Project();
        ReflectionTestUtils.setField(p, "id", id);
        var job = new Allocation();
        ReflectionTestUtils.setField(job, "id", id);
        job.setProject(p);
        job.setStatus(AllocationStatus.ACTIVE);
        job.setAllocationPercentage(percent);
        job.setStartDate(start.plusDays(from));
        job.setEndDate(start.plusDays(through));
        return job;
    }

    @Test
    void adjacentJobsDoNotStack() {
        var jobs = List.of(job(1,0,2,50),job(2,3,7,50),job(3,1,4,20));
        assertEquals(70,Staffing.peak(jobs,start,start.plusDays(8),null,null));
    }

    @Test
    void endDateCountsAndEditExcludesItself() {
        var jobs = List.of(job(1,0,2,50),job(2,2,3,40));
        assertEquals(90,Staffing.peak(jobs,start,start.plusDays(3),null,null));
        assertEquals(40,Staffing.peak(jobs,start,start.plusDays(3),1L,1L));
        assertThrows(AllocationException.class,()->Staffing.peak(jobs,start,start.plusDays(3),null,1L));
    }

    @Test
    void cancellationsAndReleasesClearCapacity() {
        for (var status : List.of(AllocationStatus.CANCELLED,AllocationStatus.COMPLETED)) {
            var job = job(1,0,2,100);
            job.setStatus(status);
            assertEquals(0,Staffing.peak(List.of(job),start,start,null,null));
        }
    }
}
