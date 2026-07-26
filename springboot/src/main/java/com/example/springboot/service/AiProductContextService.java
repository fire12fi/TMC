package com.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.entity.ChineseMedicine;
import com.example.springboot.mapper.ChineseMedicineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class AiProductContextService {

    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;

    public String buildProductContext(String userQuestion) {
        String keyword = extractKeyword(userQuestion);

        if (StrUtil.isBlank(keyword)) {
            return "当前没有识别到明确的药材或商品关键词。回答时请以通用中医药常识为主，并提醒用户咨询专业医生或药师。";
        }

        LambdaQueryWrapper<ChineseMedicine> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                .like(ChineseMedicine::getName, keyword)
                .or()
                .like(ChineseMedicine::getEffect, keyword)
                .or()
                .like(ChineseMedicine::getContent, keyword)
                .or()
                .like(ChineseMedicine::getMarketingContent, keyword)
        );
        wrapper.orderByDesc(ChineseMedicine::getSales);
        wrapper.last("LIMIT 5");

        List<ChineseMedicine> medicines = chineseMedicineMapper.selectList(wrapper);

        if (medicines == null || medicines.isEmpty()) {
            return "当前商城商品库中没有检索到与关键词【" + keyword + "】高度相关的商品。回答时不要说平台没有上架，也不要推断该药材被管控，只能说明当前检索未命中，并提醒用户咨询专业医生或药师。";
        }

        StringBuilder context = new StringBuilder();
        context.append("用户问题中识别到的商品关键词：").append(keyword).append("\n");
        context.append("以下是商城数据库中检索到的相关中药商品信息。只要这里出现商品，就必须承认商城中存在该商品，不要说未检索到，不要编造商品不存在：\n");

        for (ChineseMedicine medicine : medicines) {
            context.append("\n商品ID：").append(medicine.getId());
            context.append("\n名称：").append(nullToEmpty(medicine.getName()));
            context.append("\n功效：").append(nullToEmpty(medicine.getEffect()));
            context.append("\n简介：").append(nullToEmpty(medicine.getContent()));
            context.append("\n营销说明：").append(nullToEmpty(medicine.getMarketingContent()));
            context.append("\n产地：").append(nullToEmpty(medicine.getOrigin()));
            context.append("\n价格：").append(medicine.getPrice());
            context.append("\n库存：").append(medicine.getStore());
            context.append("\n状态：").append(nullToEmpty(medicine.getState()));
            context.append("\n销量：").append(medicine.getSales());
            context.append("\n是否处方药：").append(medicine.getIsPrescription() != null && medicine.getIsPrescription() == 1 ? "是" : "否");
            context.append("\n---");
        }

        return context.toString();
    }

    private String extractKeyword(String question) {
        if (StrUtil.isBlank(question)) {
            return "";
        }

        String text = question.trim();

        List<ChineseMedicine> medicines = chineseMedicineMapper.selectList(
                new LambdaQueryWrapper<ChineseMedicine>()
                        .select(ChineseMedicine::getName)
        );

        String matchedName = medicines.stream()
                .map(ChineseMedicine::getName)
                .filter(StrUtil::isNotBlank)
                .filter(text::contains)
                .max(Comparator.comparingInt(String::length))
                .orElse("");

        if (StrUtil.isNotBlank(matchedName)) {
            return matchedName;
        }

        String cleaned = text
                .replace("有什么功效", "")
                .replace("有哪些功效", "")
                .replace("有什么作用", "")
                .replace("有什么禁忌", "")
                .replace("禁忌是什么", "")
                .replace("可以买吗", "")
                .replace("能不能买", "")
                .replace("适合什么人", "")
                .replace("？", "")
                .replace("?", "")
                .replace("，", "")
                .replace(",", "")
                .trim();

        if (cleaned.length() > 20) {
            cleaned = cleaned.substring(0, 20);
        }

        return cleaned;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}