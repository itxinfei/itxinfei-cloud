package top.xinfei.system.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import top.xinfei.system.dbs.entity.org.CoreOrg;

/**
 * 组织视图对象
 * 
 * @author mr.g
 */
@Data
public class OrgVO extends CoreOrg {

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Boolean hasChildren;

}
