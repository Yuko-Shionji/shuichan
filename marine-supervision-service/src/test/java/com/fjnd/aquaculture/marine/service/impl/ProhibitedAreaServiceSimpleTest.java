package com.fjnd.aquaculture.marine.service.impl;

import com.fjnd.aquaculture.marine.entity.dto.CoordinateDTO;
import com.fjnd.aquaculture.marine.entity.dto.ProhibitedAreaDTO;

import java.util.Map;

/**
 * 禁养区管理服务简单测试类
 */
public class ProhibitedAreaServiceSimpleTest {

    public static void main(String[] args) {
        ProhibitedAreaServiceImpl prohibitedAreaService = new ProhibitedAreaServiceImpl();
        
        // 测试初始化
        System.out.println("=== 初始化测试 ===");
        
        // 测试1：验证坐标是否在禁养区内
        System.out.println("\n=== 测试1：验证坐标是否在禁养区内 ===");
        CoordinateDTO coordinateIn = new CoordinateDTO();
        coordinateIn.setLongitude(119.6520);
        coordinateIn.setLatitude(26.5813);
        
        CoordinateDTO coordinateOut = new CoordinateDTO();
        coordinateOut.setLongitude(119.7000);
        coordinateOut.setLatitude(26.6000);
        
        System.out.println("验证坐标 (119.6520, 26.5813) 是否在禁养区内...");
        Map<String, Object> resultIn = prohibitedAreaService.validateCoordinateInProhibitedArea(coordinateIn);
        System.out.println("验证结果: " + resultIn);
        
        System.out.println("\n验证坐标 (119.7000, 26.6000) 是否在禁养区内...");
        Map<String, Object> resultOut = prohibitedAreaService.validateCoordinateInProhibitedArea(coordinateOut);
        System.out.println("验证结果: " + resultOut);
        
        // 测试2：添加禁养区
        System.out.println("\n=== 测试2：添加禁养区 ===");
        ProhibitedAreaDTO newArea = new ProhibitedAreaDTO();
        newArea.setAreaName("测试禁养区");
        newArea.setAreaType(1);
        newArea.setBoundaryCoordinates("[{\"longitude\":119.6463,\"latitude\":26.5871},{\"longitude\":119.6578,\"latitude\":26.5871},{\"longitude\":119.6578,\"latitude\":26.5756},{\"longitude\":119.6463,\"latitude\":26.5756}]");
        newArea.setArea(500000.0);
        newArea.setStatus(1);
        newArea.setRemarks("测试禁养区备注");
        
        Object addResult = prohibitedAreaService.addProhibitedArea(newArea);
        System.out.println("添加禁养区结果: " + addResult);
        
        System.out.println("\n=== 所有测试完成 ===");
    }
}