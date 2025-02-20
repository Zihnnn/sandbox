package com.saren.sandbox.logging;

import org.aspectj.lang.annotation.Pointcut;

public class LogServicePointcut {

    // Documentation https://www.baeldung.com/spring-aop-pointcut-tutorial

    @Pointcut("@annotation(org.springframework.web.bind.annotation.RequestMapping) ||"
            + " @annotation(org.springframework.web.bind.annotation.PatchMapping) ||"
            + " @annotation(org.springframework.web.bind.annotation.PutMapping) ||"
            + " @annotation(org.springframework.web.bind.annotation.DeleteMapping) ||"
            + " @annotation(org.springframework.web.bind.annotation.GetMapping) ||"
            + " @annotation(org.springframework.web.bind.annotation.PostMapping)")
    public void allSpringRestMappings() {}

    // public *                     Any return value
    // com.saren.sandbox.service..  Any package under com.saren.sandbox.service
    // *Service                     Any class ending with Service
    // .*(..)                       Any method with 0-M parameters
    @Pointcut("(execution(public * com.saren.sandbox.service..*Service.*(..)))")
    public void allSandboxServiceMethods() {}

    @Pointcut("@annotation(com.saren.sandbox.logging.annotation.LogMethod)")
    public void annotationLogMethod() {}
}
