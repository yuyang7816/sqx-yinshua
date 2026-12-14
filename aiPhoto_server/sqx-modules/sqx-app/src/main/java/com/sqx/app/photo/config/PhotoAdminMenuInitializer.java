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
 * 启动时补全相册业务管理菜单，避免仅执行旧版菜单脚本时缺少冲印入口。
 */
@Slf4j
@Component
@Order(0)
public class PhotoAdminMenuInitializer implements ApplicationRunner {

    private static final Long DEFAULT_ROLE_ID = 1L;
    private static final String PRINT_MENU_URL = "photoPrint";
    private static final String REPAIR_PARENT_NAME = "修复业务";

    @Autowired
    private ISysMenuService iSysMenuService;
    @Autowired
    private ISysRoleMenuService iSysRoleMenuService;

    @Override
    public void run(ApplicationArguments args) {
        ensurePrintMenu();
    }

    private void ensurePrintMenu() {
        SysMenuEntity menu = findPrintMenu();
        if (menu == null) {
            SysMenuEntity parent = findRepairParentMenu();
            if (parent == null) {
                log.warn("修复业务菜单不存在，跳过冲印商品菜单初始化");
                return;
            }
            menu = new SysMenuEntity();
            menu.setParentId(parent.getMenuId());
            menu.setName("冲印商品");
            menu.setUrl(PRINT_MENU_URL);
            menu.setType(1);
            menu.setOrderNum(4);
            iSysMenuService.save(menu);
            log.info("已初始化冲印商品管理菜单，menu_id={}", menu.getMenuId());
        }
        ensureRoleMenu(DEFAULT_ROLE_ID, menu.getMenuId());
    }

    private SysMenuEntity findPrintMenu() {
        return iSysMenuService.getOne(
                Wrappers.<SysMenuEntity>lambdaQuery()
                        .eq(SysMenuEntity::getUrl, PRINT_MENU_URL)
                        .last("LIMIT 1"),
                false
        );
    }

    private SysMenuEntity findRepairParentMenu() {
        SysMenuEntity parent = iSysMenuService.getOne(
                Wrappers.<SysMenuEntity>lambdaQuery()
                        .eq(SysMenuEntity::getName, REPAIR_PARENT_NAME)
                        .eq(SysMenuEntity::getType, 0)
                        .eq(SysMenuEntity::getParentId, 0L)
                        .last("LIMIT 1"),
                false
        );
        return parent != null ? parent : iSysMenuService.getById(302L);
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
