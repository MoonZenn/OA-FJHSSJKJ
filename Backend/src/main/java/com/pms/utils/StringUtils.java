package com.pms.utils;

import cn.hutool.core.util.StrUtil;

public class StringUtils extends StrUtil {
    public static boolean isBlank(CharSequence str) {
        return StrUtil.isBlank(str);
    }

    public static boolean isNotBlank(CharSequence str) {
        return StrUtil.isNotBlank(str);
    }
}
