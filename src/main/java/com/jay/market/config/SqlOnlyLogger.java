package com.jay.market.config;

import org.apache.ibatis.logging.Log;

/**
 * 只把 MyBatis 实际执行的 SQL 打到控制台，忽略会话、参数和结果集。
 */
public class SqlOnlyLogger implements Log {

    public SqlOnlyLogger(String clazz) {
    }

    @Override
    public boolean isDebugEnabled() {
        return true;
    }

    @Override
    public boolean isTraceEnabled() {
        return false;
    }

    @Override
    public void error(String s, Throwable e) {
        System.err.println(s);
        e.printStackTrace(System.err);
    }

    @Override
    public void error(String s) {
        System.err.println(s);
    }

    @Override
    public void debug(String s) {
        if (s != null && s.contains("Preparing:")) {
            int idx = s.indexOf("Preparing:");
            System.out.println(s.substring(idx + "Preparing:".length()).trim());
        }
    }

    @Override
    public void trace(String s) {
    }

    @Override
    public void warn(String s) {
    }
}
