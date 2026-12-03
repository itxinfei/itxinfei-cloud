package top.xinfei.log.dbs.dao;

import org.springframework.stereotype.Repository;
import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.log.dbs.dao.mapper.LogOperateMapper;
import top.xinfei.log.dbs.entity.LogOperate;

/**
 * @author mr.g
 */
@Repository
public class LogOperateDao extends XinfeiServiceImpl<LogOperateMapper, LogOperate> {
}
