package com.sqx.app.support;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;

/**
 * 单元测试中初始化 MyBatis-Plus 实体缓存，避免 LambdaWrapper 报错。
 */
public final class MybatisPlusTestHelper {

    private MybatisPlusTestHelper() {
    }

    public static void initEntity(Class<?>... entityClasses) {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        for (Class<?> entityClass : entityClasses) {
            TableInfoHelper.initTableInfo(assistant, entityClass);
        }
    }
}
