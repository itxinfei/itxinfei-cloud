package top.xinfei.system.dbs.dao.params;

import org.springframework.stereotype.Repository;
import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.core.dbs.support.Wrappers;
import top.xinfei.system.dbs.dao.params.mapper.CoreParamsMapper;
import top.xinfei.system.dbs.entity.params.CoreParam;

/**
 * 参数数据访问对象
 * 
 * @author mr.g
 */
@Repository
public class CoreParamsDao extends XinfeiServiceImpl<CoreParamsMapper, CoreParam> {

	/**
	 * 通过Code获取参数值
	 *
	 * @param code 参数编码
	 * @return 参数值
	 */
	public String selectValueByCode(String code) {
		return super.getObjAs(Wrappers.getQueryWrapper().select(CoreParam::getValue).eq(CoreParam::getCode, code), String.class);
	}
}
