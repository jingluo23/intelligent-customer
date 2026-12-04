package com.jingluo.customer.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.jingluo.customer.constants.BaseConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 17:24
 * @Desc: 数据库健康检查组件
 * @Note: 在应用启动时检查数据库连接配置是否正确
 */
@Component
public class DatabaseHealthCheck implements CommandLineRunner {

    //环境配置读取器: 获取 application.yml 中的数据源配置
    private final Environment env;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public DatabaseHealthCheck(Environment env) {
        this.env = env;
    }

    @Override
    public void run(String... args) {
        System.out.println("正在检查数据库连接配置...");

        // 从环境变量中获取数据库配置
        String url = env.getProperty(BaseConstants.STRING_KEY_DATASOURCE_URL);
        String username = env.getProperty(BaseConstants.STRING_KEY_DATASOURCE_USERNAME);
        String password = env.getProperty(BaseConstants.STRING_KEY_DATASOURCE_PASSWORD);

        // 检查是否所有必需的属性都已配置
        if (StringUtils.isBlank(url) || StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
            System.err.println("✗ 数据库配置缺失或不完整，请检查 application.yml 文件中的 spring.datasource 配置项");
            System.err.println("  必需配置项包括:");
            System.err.println("    - url");
            System.err.println("    - username");
            System.err.println("    - password");

            if (StringUtils.isBlank(url)) {
                System.err.println("  缺失: spring.datasource.url");
            }

            if (StringUtils.isBlank(username)) {
                System.err.println("  缺失: spring.datasource.username");
            }

            if (StringUtils.isBlank(password)) {
                System.err.println("  缺失: spring.datasource.password");
            }

            System.exit(BaseConstants.INTEGER_1);
            return;
        }

        // 创建临时数据源进行连接测试
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        // 设置一些基本的连接池参数以确保快速测试
        dataSource.setInitialSize(BaseConstants.INTEGER_1);
        dataSource.setMinIdle(BaseConstants.INTEGER_1);
        dataSource.setMaxActive(BaseConstants.INTEGER_5);
        dataSource.setMaxWait(BaseConstants.INTEGER_DB_CHECK_MAX_WAIT_MS); // 5秒超时

        //dataSource本身也是AutoCloseable资源(Java9+允许直接引用已有变量), 一并交给try-with-resources管理:
        //离开try块时先自动关连接、再关连接池, 即使中途发生异常也能保证资源被释放
        try (dataSource; Connection connection = dataSource.getConnection()) {
            // 测试连接
            DatabaseMetaData metaData = connection.getMetaData();

            System.out.println("✓ 数据库连接配置检查通过！");
            System.out.println("  数据库产品名称: " + metaData.getDatabaseProductName());
            System.out.println("  数据库版本: " + metaData.getDatabaseProductVersion());
            System.out.println("  连接URL: " + url);
            System.out.println("  用户名: " + username);
        } catch (SQLException e) {
            System.err.println("✗ 数据库连接配置存在问题，请检查以下信息：");
            System.err.println("  数据库URL: " + url);
            System.err.println("  用户名: " + username);
            System.err.println("  错误详情: " + e.getMessage());
            System.err.println("\n请确保：");
            System.err.println("  1. MySQL服务已启动");
            System.err.println("  2. 数据库URL配置正确");
            System.err.println("  3. 用户名和密码正确");
            System.err.println("  4. 数据库'fast'已创建");
            System.err.println("  5. 网络连接正常");
            System.err.println("  6. MySQL驱动版本兼容");

            // 关闭应用
            System.exit(BaseConstants.INTEGER_1);
        }
    }
}
