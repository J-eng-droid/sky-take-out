package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 公共字段自动填充切面
 *
 * <p>拦截 {@code com.sky.mapper} 包下标注了 {@link AutoFill} 的方法，
 * 通过反射为实体对象的 create_time、create_user、update_time、update_user 四个属性赋值，
 * 避免在每个 Service 方法中重复编写赋值代码。</p>
 *
 * <p>使用约定：被注解方法的第一个参数必须是待操作的实体对象（且具备这四个字段的 setter）。</p>
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {

    /**
     * 切入点：拦截 mapper 包下所有标注了 @AutoFill 的方法
     */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointCut() {
    }

    /**
     * 前置通知：在目标方法执行前完成公共字段填充
     *
     * @param joinPoint 连接点
     */
    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint) {
        log.info("开始进行公共字段自动填充......");

        // 1、获取被拦截的方法签名，进而拿到方法上的 @AutoFill 注解，读取操作类型
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        if (autoFill == null) {
            // 理论上不会发生，兜底避免空指针
            return;
        }
        OperationType operationType = autoFill.value();

        // 2、获取被拦截方法的参数，约定第一个参数为实体对象
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            log.warn("@AutoFill 标注的方法 {} 没有参数，跳过公共字段填充", signature.getName());
            return;
        }
        Object entity = args[0];
        if (entity == null) {
            log.warn("@AutoFill 标注的方法 {} 第一个参数为 null，跳过公共字段填充", signature.getName());
            return;
        }

        // 3、准备填充的数据
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        // 4、根据操作类型，通过反射调用实体类的 setter 完成赋值
        try {
            if (operationType == OperationType.INSERT) {
                // 新增：创建时间、修改时间、创建人、修改人全部填充
                Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setCreateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

                setCreateTime.invoke(entity, now);
                setUpdateTime.invoke(entity, now);
                setCreateUser.invoke(entity, currentId);
                setUpdateUser.invoke(entity, currentId);
            } else if (operationType == OperationType.UPDATE) {
                // 修改：只填充修改时间和修改人
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

                setUpdateTime.invoke(entity, now);
                setUpdateUser.invoke(entity, currentId);
            }
        } catch (ReflectiveOperationException e) {
            // 填充失败说明实体字段与约定不符，属于编码错误，直接抛出避免写入不完整的数据
            log.error("公共字段自动填充失败，方法：{}，实体：{}", signature.getName(), entity.getClass().getName(), e);
            throw new IllegalStateException("公共字段自动填充失败：" + entity.getClass().getSimpleName(), e);
        }

        log.info("公共字段自动填充完成，操作类型：{}", operationType);
    }
}
