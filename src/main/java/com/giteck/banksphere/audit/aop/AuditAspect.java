package com.giteck.banksphere.audit.aop;

import com.giteck.banksphere.audit.domain.AuditResult;
import com.giteck.banksphere.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {
    private final AuditService service;

    @Around("@annotation(a)")
    public Object around(ProceedingJoinPoint p, Audited a) throws Throwable {
        long t = System.currentTimeMillis();
        try {
            Object r = p.proceed();
            service.record(a.action(), a.module(), AuditResult.SUCCESS, "OK " + p.getSignature().toShortString() + " en " + (System.currentTimeMillis() - t) + " ms");
            return r;
        } catch (Throwable e) {
            service.record(a.action(), a.module(), AuditResult.FAILURE, e.getClass().getSimpleName() + " : " + e.getMessage());
            throw e;
        }
    }
}
