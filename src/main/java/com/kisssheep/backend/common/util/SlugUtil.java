package com.kisssheep.backend.common.util;

import com.github.promeg.pinyinhelper.Pinyin;
import org.springframework.stereotype.Component;

public class SlugUtil {
    /**
     * 逻辑链：
     *   ① Pinyin.toPinyin(title, "-")     → "spring-boot-3-shi-zhan-bi-ji"
     *   ② 转小写                           →
     *   "spring-boot-3-shi-zhan-bi-ji"
     *   ③ 去掉非 a-z / 0-9 / - 的字符     正则 [^a-z0-9\\-] → ""
     *   ④ 合并连续横线 -{2,} → "-"
     *   ⑤ trim 首尾的 "-"
     * @param title
     * @return
     */
    //使用静态类方法 全局可以访问
    public static String toSlug(String title){
        //实现标题向slug的转换 汉语->拼音
        if (title == null || title.isEmpty()){
            //标题空
            return "";
        }
        ///重点 正则表达式的学习
        //转拼音
        String slug = Pinyin.toPinyin(title, "-");
        //转小写
        slug = slug.toLowerCase();
        //去掉非法字符 -- 正则校验
        slug = slug.replaceAll("[^a-z0-9\\-]", "");
        //合并连续横线
        slug = slug.replaceAll("-{2,}", "-");
        //去掉首尾的横线
        slug = slug.trim();
        return slug;
    }

    /**
     * 去掉html标签 更加方便的展示内容
     */
    public static String removeHtmlTag(String content){
        if (content == null || content.isEmpty()){
            return "";
        }
        //正则表达式
        String regex = "<[^>]+>";
        //去除html标签
        return content.replaceAll(regex, "");
    }
}
