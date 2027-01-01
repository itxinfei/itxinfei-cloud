package com.itxinfei.system.service.role.impl;

import cn.hutool.core.util.NumberUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.core.auth.utils.ShieldUtil;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.exception.throwable.ItxinfeiException;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.system.dbs.dao.client.CoreClientDao;
import com.itxinfei.system.dbs.dao.role.CoreFunctionMenuDao;
import com.itxinfei.system.dbs.dao.role.CoreTopMenuDao;
import com.itxinfei.system.dbs.dao.role.mapper.CoreTopMenuMapper;
import com.itxinfei.system.dbs.entity.client.CoreClient;
import com.itxinfei.system.dbs.entity.function.CoreFunctionMenu;
import com.itxinfei.system.dbs.entity.function.CoreTopMenu;
import com.itxinfei.system.service.role.CoreMenuService;
import com.itxinfei.system.vo.MenuClientVO;
import com.itxinfei.system.vo.MenuSelectVO;
import com.itxinfei.system.vo.MenuVO;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.itxinfei.common.constants.ServiceCodeConstants.CODE_EXIST;
import static com.itxinfei.common.constants.ServiceCodeConstants.NOT_FOUND_CLIENT;
import static com.itxinfei.common.constants.ServiceCodeConstants.NOT_LOGIN;

/**
 * 顶部菜单实现类
 * 
 * @author itxinfei（心飞为你飞）
 */
@Service
@RequiredArgsConstructor
public class CoreMenuServiceImpl extends BaseServiceImpl<CoreTopMenuMapper, CoreTopMenu> implements CoreMenuService {

    private final CoreTopMenuDao menuDao;
    private final CoreFunctionMenuDao functionMenuDao;
    private final CoreClientDao clientDao;

    private final String ROLE_MENU_ID = "select menu_id from tb_core_role_menu where role_id in ({})";

    @Override
    public List<Long> listFunctionId(Long menuId) {
        return functionMenuDao.listFunctionId(menuId);
    }

    @Override
    public boolean saveFunction(Long menuId, List<Long> functions) {
        functionMenuDao.removeByMenuId(menuId);

        if (Fc.isEmpty(functions)){
            return true;
        }

        List<CoreFunctionMenu> functionMenuList = new ArrayList<>();
        functions.forEach(id->{
			CoreFunctionMenu functionMenu = new CoreFunctionMenu();
            functionMenu.setFunctionId(id);
            functionMenu.setMenuId(menuId);
            functionMenuList.add(functionMenu);
        });
        return functionMenuDao.addBatchSomeColumn(functionMenuList);
    }

    @Override
    public List<MenuVO> roleMenu() {
        ItxinfeiAssert.notNull(ShieldUtil.getUserId(), ItxinfeiError.Auth, NOT_LOGIN);

		Optional<Long> clientId = clientDao.queryIdByCode(ShieldUtil.getClientCode());
		return menuDao.listMenuByClientIdRoleId(clientId.orElseThrow(()->new ItxinfeiException(ItxinfeiError.NotFind.getCode(), NOT_FOUND_CLIENT)), ShieldUtil.isRoot() ? null : ShieldUtil.getUserRole());
    }

    @Override
    public List<MenuClientVO> selectList(Long clientId) {
        ItxinfeiAssert.notNull(ShieldUtil.getUserId(), ItxinfeiError.Auth, NOT_LOGIN);
        return menuDao.selectList(clientId, ShieldUtil.isRoot() ? null : ShieldUtil.getUserRole());
    }

	@Override
	public Long create(CoreTopMenu topMenu) {
		topMenu.setId(null);
		ItxinfeiAssert.notTrue(menuDao.existsByField(CoreTopMenu::getCode,topMenu.getCode()),ItxinfeiError.Business, CODE_EXIST);

		topMenu.setStatus(Fc.toBoolean(topMenu.getStatus(), Boolean.TRUE));
		topMenu.setSortNum(Fc.toInt(topMenu.getSortNum(), 1));
		menuDao.save(topMenu);
		return topMenu.getId();
	}

	@Override
	public boolean editById(CoreTopMenu topMenu) {
		ItxinfeiAssert.notTrue(menuDao.existsByCodeNeId(topMenu.getCode(), topMenu.getId()), ItxinfeiError.Business, CODE_EXIST);
		return menuDao.updateAllById(topMenu);
	}

	@Override
	public boolean updateStatusById(Long id, Boolean status) {
		return menuDao.switchById(id, status);
	}

	@Override
	public List<MenuSelectVO> clientMenu() {
		List<MenuClientVO> menuList = selectList(null);
		List<CoreClient> coreClients = clientDao.list();

		return coreClients.stream().map(client -> {
			MenuSelectVO menuSelectVO = new MenuSelectVO()
					.setName(client.getName())
					.setId(client.getId())
					.setChildren(menuList.stream().filter(topMenu -> NumberUtil.equals(topMenu.getClientId(),client.getId())).toList());

			menuSelectVO.setHasChildren(Fc.isNotEmpty(menuSelectVO.getChildren()));
			return menuSelectVO;
		}).toList();
	}

}
