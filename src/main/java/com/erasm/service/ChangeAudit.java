package com.erasm.service;

import com.erasm.dto.response.Identified;
import com.erasm.enums.AuditAction;
import com.erasm.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Runs inside the service transaction. Allocation and workflow transitions have dedicated events.
@Aspect
@Component
@RequiredArgsConstructor
public class ChangeAudit {
    private final AuditLogService audit;

    @AfterReturning(pointcut = "within(com.erasm.service.*Service) && !within(com.erasm.service.AllocationService)"
            + " && (execution(public * create*(..)) || execution(public * update*(..)) || execution(public * delete*(..)))",
            returning = "result")
    public void record(JoinPoint call, Object result) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails actor)) return;
        String method = call.getSignature().getName();
        AuditAction action = method.startsWith("create") ? AuditAction.CREATE
                : method.startsWith("delete") ? AuditAction.DELETE : AuditAction.UPDATE;
        String entity = call.getSignature().getDeclaringType().getSimpleName()
                .replace("Service", "").replace("ResourceRequest", "Resource Request");
        Long id = result instanceof Identified saved ? saved.getId() : (Long) call.getArgs()[0];
        audit.recordAction(actor.getUser().getEmployee(), action, entity, id,
                entity + " " + action.name().toLowerCase(java.util.Locale.ROOT) + "d");
    }
}
