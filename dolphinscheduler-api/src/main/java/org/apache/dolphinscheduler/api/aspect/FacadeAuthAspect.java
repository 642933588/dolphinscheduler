package org.apache.dolphinscheduler.api.aspect;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.exception.InnerAuthException;
import com.ruoyi.common.core.utils.ServletUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.annotation.InnerAuth;
import org.apache.dolphinscheduler.api.annotation.FacadeAuth;
import org.apache.dolphinscheduler.api.enums.Status;
import org.apache.dolphinscheduler.api.security.Authenticator;
import org.apache.dolphinscheduler.api.service.extend.ExtendSysUserService;
import org.apache.dolphinscheduler.common.constants.Constants;
import org.apache.dolphinscheduler.common.enums.Flag;
import org.apache.dolphinscheduler.common.thread.ThreadLocalContext;
import org.apache.dolphinscheduler.dao.entity.User;
import org.apache.dolphinscheduler.dao.mapper.UserMapper;
import org.apache.http.HttpStatus;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 内部服务调用验证处理
 *
 * @author ruoyi
 */
@Aspect
@Component
public class FacadeAuthAspect implements Ordered
{
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ExtendSysUserService extendSysUserService;

    @Around("@annotation(facadeAuth)")
    public Object innerAround(ProceedingJoinPoint point, FacadeAuth facadeAuth) throws Throwable
    {
        String token = ServletUtils.getRequest().getHeader("token");

       Integer userId = userMapper.queryUserIdByToken(token, new Date());
        if (userId == null) {
            throw new InnerAuthException("没有内部访问权限，不允许访问");
        }

        User user = extendSysUserService.selectById(userId);
        if (user == null) {
            throw new InnerAuthException("没有内部访问权限，不允许访问");
        }
        //TODO  check user state
//        if (user.getState() == Flag.NO.ordinal()) {
//            throw new InnerAuthException("没有内部访问权限，不允许访问");
//        }

        try
        {
            SecurityContextHolder.set(Constants.SESSION_USER, user);
            // 执行原有逻辑
            Object obj = point.proceed();
            SecurityContextHolder.remove();
            return obj;
        }
        catch (Throwable e)
        {
            throw e;
        }
    }

    /**
     * 确保在权限认证aop执行前执行
     */
    @Override
    public int getOrder()
    {
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
