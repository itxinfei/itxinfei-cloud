package com.itxinfei.core.dbs.support;

import cn.hutool.core.collection.ListUtil;
import com.mybatisflex.core.query.CPI;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.util.LambdaGetter;
import com.itxinfei.core.dbs.page.PaginationContext;
import com.itxinfei.core.util.utils.Fc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 扩展QueryWrapper
 *
 * @author itxinfei（心飞为你飞）
 */
public class Wrappers {

	public final static List<String> EXCLUDE = ListUtil.of("pageNum", "pageSize", "asc", "desc", "tenantCode");

    public static QueryWrapper getQueryWrapper() {
        QueryWrapper wrapper = QueryWrapper.create();
        CPI.setOrderBys(wrapper, PaginationContext.orderBy());
        return wrapper;
    }

    public static <T> QueryWrapper getQueryWrapper(T entity) {
        QueryWrapper wrapper = QueryWrapper.create(entity);
        CPI.setOrderBys(wrapper, PaginationContext.orderBy());
        return wrapper;
    }

    public static QueryWrapper getQueryWrapper(Map<String, Object> query) {
        if (Fc.isEmpty(query)) {
            return QueryWrapper.create();
        }
        return getQueryWrapper(query, EXCLUDE);
    }

	public static QueryWrapper getQueryWrapper(Map<String, Object> query, String prefix) {
        if (Fc.isEmpty(query)) {
            return QueryWrapper.create();
        }
		Map<String, Object> newMap = new HashMap<>();
		query.forEach((key, value) -> {
			if (!EXCLUDE.contains(key)) {
				newMap.put(prefix+"."+key, value);
			}
		});
		return getQueryWrapper(newMap, EXCLUDE);
	}

    public static QueryWrapper getQueryWrapper(Map<String, Object> query, List<String> exclude) {
        exclude.forEach(query::remove);
        QueryWrapper qw = QueryWrapper.create();
        CPI.setOrderBys(qw, PaginationContext.orderBy());
        SqlWrapper.buildCondition(qw, query);
        return qw;
    }

    public static TreeWrapper getTreeWrapper(String id, String parentId) {
        TreeWrapper wrapper = new TreeWrapper(id,parentId);
        CPI.setOrderBys(wrapper, PaginationContext.orderBy());
        return wrapper;
    }

    public static <T> TreeWrapper getTreeWrapper(LambdaGetter<T> id, LambdaGetter<T> parentId) {
        TreeWrapper wrapper = new TreeWrapper(id, parentId);
        CPI.setOrderBys(wrapper, PaginationContext.orderBy());
        return wrapper;
    }
}
