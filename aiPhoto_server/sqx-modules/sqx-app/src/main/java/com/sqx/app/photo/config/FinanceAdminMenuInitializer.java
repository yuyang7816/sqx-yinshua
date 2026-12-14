package com.sqx.app.photo.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sqx.system.db.entity.SysMenuEntity;
import com.sqx.system.db.entity.SysRoleMenuEntity;
import com.sqx.system.db.service.ISysMenuService;
import com.sqx.system.db.service.ISysRoleMenuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 启动时补全财务管理菜单，避免仅执行旧版菜单脚本时缺少财务入口。
 */
@Slf4j
@Component
@Order(1)
public class FinanceAdminMenuInitializer implements ApplicationRunner {

    private static final Long DEFAULT_ROLE_ID = 1L;
    private static final String FINANCE_PARENT_NAME = "财务管理";

    @Autowired
    private ISysMenuService iSysMenuService;
    @Autowired
    private ISysRoleMenuService iSysRoleMenuService;

    @Override
    public void run(ApplicationArguments args) {
        ensureFinanceMenus();
    }

    private void ensureFinanceMenus() {
        SysMenuEntity parent = findFinanceParentMenu();
        if (parent == null) {
            parent = new SysMenuEntity();
            parent.setParentId(0L);
            parent.setName(FINANCE_PARENT_NAME);
            parent.setType(0);
            parent.setIcon("Wallet");
            parent.setOrderNum(8);
            iSysMenuService.save(parent);
            log.info("已初始化财务管理目录菜单，menu_id={}", parent.getMenuId());
        }
        ensureRoleMenu(DEFAULT_ROLE_ID, parent.getMenuId());

        ensureChildMenu(parent.getMenuId(), "提现管理", "financeWithdraw", 1);
        ensureChildMenu(parent.getMenuId(), "用户钱包", "userWallet", 2);
        ensureChildMenu(parent.getMenuId(), "资金明细", "userWalletTransaction", 3);
    }

    private void ensureChildMenu(Long parentId, String name, String url, int orderNum) {
        SysMenuEntity menu = iSysMenuService.getOne(
                Wrappers.<SysMenuEntity>lambdaQuery()
                        .eq(SysMenuEntity::getUrl, url)
                        .last("LIMIT 1"),
                false
        );
        if (menu == null) {
            menu = new SysMenuEntity();
            menu.setParentId(parentId);
            menu.setName(name);
            menu.setUrl(url);
            menu.setType(1);
            menu.setOrderNum(orderNum);
            iSysMenuService.save(menu);
            log.info("已初始化{}菜单，menu_id={}", name, menu.getMenuId());
        }
        ensureRoleMenu(DEFAULT_ROLE_ID, menu.getMenuId());
    }

    private SysMenuEntity findFinanceParentMenu() {
        return iSysMenuService.getOne(
                Wrappers.<SysMenuEntity>lambdaQuery()
                        .eq(SysMenuEntity::getName, FINANCE_PARENT_NAME)
                        .eq(SysMenuEntity::getType, 0)
                        .eq(SysMenuEntity::getParentId, 0L)
                        .last("LIMIT 1"),
                false
        );
    }

    private void ensureRoleMenu(Long roleId, Long menuId) {
        long count = iSysRoleMenuService.count(
                Wrappers.<SysRoleMenuEntity>lambdaQuery()
                        .eq(SysRoleMenuEntity::getRoleId, roleId)
                        .eq(SysRoleMenuEntity::getMenuId, menuId)
        );
        if (count == 0) {
            SysRoleMenuEntity roleMenu = new SysRoleMenuEntity();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            iSysRoleMenuService.save(roleMenu);
        }
    }
}
