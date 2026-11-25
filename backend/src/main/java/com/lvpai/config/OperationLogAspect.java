package com.lvpai.config;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvpai.common.LoginUser;
import com.lvpai.common.OpLog;
import com.lvpai.entity.SysOperationLog;
import com.lvpai.mapper.SysOperationLogMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 操作日志切面（需求 4.3 sys_operation_log）。
 * 拦截标注 @OpLog 的写方法，记录操作人、模块、动作、URI、方法、入参、IP 与耗时。
 * 日志失败不影响主流程（try/catch 吞掉），避免审计把业务拖挂。
 */
@Aspect
@Component
public class OperationLogAspect {

    @Resource
    private SysOperationLogMapper logMapper;

    @Around("@annotation(com.lvpai.common.OpLog)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = pjp.proceed();
        try {
            MethodSignature sig = (MethodSignature) pjp.getSignature();
            Method method = sig.getMethod();
            OpLog ann = method.getAnnotation(OpLog.class);
            SysOperationLog log = new SysOperationLog();
            log.setOperatorId(LoginUser.id());
            log.setModule(ann.module());
            log.setAction(ann.action());
            HttpServletRequest req = currentRequest();
            if (req != null) {
                log.setRequestUri(req.getRequestURI());
                log.setRequestMethod(req.getMethod());
                log.setIp(clientIp(req));
            }
            String params = Arrays.toString(pjp.getArgs());
            log.setParams(params.length() > 500 ? params.substring(0, 500) : params);
            log.setCostMs((int) (System.currentTimeMillis() - start));
            log.setCreateTime(LocalDateTime.now());
            logMapper.insert(log);
        } catch (Exception ignore) {
            // 审计失败不阻断业务
        }
        return result;
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null : attrs.getRequest();
    }

    private String clientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty()) {
            return ip.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}
