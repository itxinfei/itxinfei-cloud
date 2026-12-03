package top.xinfei.core.auth.user;

import top.xinfei.core.auth.utils.constant.RoleConstant;
import top.xinfei.core.auth.dto.UserInfo;
import top.xinfei.core.auth.utils.ShieldUtil;
import top.xinfei.core.auth.utils.LoginUserContext;
import top.xinfei.core.util.user.UserConfig;
import top.xinfei.core.util.user.model.UserDto;
import top.xinfei.core.util.utils.BeanUtil;
import top.xinfei.core.util.utils.Fc;

import java.util.Optional;

/**
 * 默认的返回用户信息
 *
 * @author mr.g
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
