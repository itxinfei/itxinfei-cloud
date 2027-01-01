package com.itxinfei.core.auth.user;

import com.itxinfei.core.auth.utils.constant.RoleConstant;
import com.itxinfei.core.auth.dto.UserInfo;
import com.itxinfei.core.auth.utils.ShieldUtil;
import com.itxinfei.core.auth.utils.LoginUserContext;
import com.itxinfei.core.util.user.UserConfig;
import com.itxinfei.core.util.user.model.UserDto;
import com.itxinfei.core.util.utils.BeanUtil;
import com.itxinfei.core.util.utils.Fc;

import java.util.Optional;

/**
 * 默认的返回用户信息
 *
 * @author itxinfei（心飞为你飞）
 */
public class DefaultUserConfig implements UserConfig {

    @Override
    public UserDto queryUser() {
        UserInfo userInfo = Optional.ofNullable(LoginUserContext.get()).orElse(new UserInfo());
        UserDto userDto = BeanUtil.copyProperties(userInfo, UserDto.class);
        userDto.setRoot(Fc.contains(userInfo.getRoleIds(), RoleConstant.ROOT_ID));
        userDto.setTenantCode(ShieldUtil.getTenantCode());
        return userDto;
    }

}
