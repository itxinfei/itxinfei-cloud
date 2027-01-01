package com.itxinfei.core.auth.config.data;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestTemplate;
import com.itxinfei.core.auth.utils.constant.ClientNameConstant;
import com.itxinfei.core.deploy.property.ItxinfeiProperties;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.GuavaCache;
import com.itxinfei.core.util.utils.MapUtil;
import com.itxinfei.core.util.utils.SpringUtil;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2022-09-07 19:45
 */
public class SystemClient {

    private static final GuavaCache<Map<String,Object>> CLIENT_CACHE = GuavaCache.getInstance(1L, TimeUnit.MINUTES);

    public static String client(String code){

        Map<String,Object> map = CLIENT_CACHE.get(code);
        if (Fc.isNull(map)){
            ItxinfeiProperties.SERVER server = SpringUtil.getBean(ItxinfeiProperties.class).getServer();
            if (server == ItxinfeiProperties.SERVER.BOOT){
                try {
                    map = SpringUtil.getBean(JdbcTemplate.class).queryForMap("select name,client_code as clientCode,client_secret as clientSecret,access_token_validity as accessTokenValidity,refresh_token_validity as refreshTokenValidity from tb_core_client where client_code = ?",code);
                } catch (EmptyResultDataAccessException e){
                    map = null;
                }
            }else {
                R<Map<String,Object>> r = SpringUtil.getBean(RestTemplate.class).getForObject("http://"+ ClientNameConstant.getInstance().getItxinfeiSystem()+"/core/client/getClientByClientCode?clientCode="+code, R.class);
                map = r.getData();
            }
            CLIENT_CACHE.put(code,map);
        }
        if (Fc.isEmpty(map)){
            return null;
        }
        return MapUtil.getStr(map,"clientSecret");
    }

}
