package com.fjnd.aquaculture.marine.service.impl;

import com.fjnd.aquaculture.marine.entity.dto.CoordinateDTO;
import com.fjnd.aquaculture.marine.entity.dto.ProhibitedAreaDTO;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 禁养区管理服务Maven测试类
 */
public class ProhibitedAreaServiceMavenTest {

    @Test
    public void testValidateCoordinateInProhibitedArea() {
        ProhibitedAreaServiceImpl prohibitedAreaService = new ProhibitedAreaServiceImpl();
        
        // 测试坐标是否在禁养区内
        CoordinateDTO coordinateIn = new CoordinateDTO();
        coordinateIn.setLongitude(119.6520);
        coordinateIn.setLatitude(26.5813);
        
        Map<String, Object> result = prohibitedAreaService.validateCoordinateInProhibitedArea(coordinateIn);
        assertNotNull(result, "验证结果不能为空");
        System.out.println("坐标验证结果: " + result);
    }

    @Test
    public void testAddProhibitedArea() {
        ProhibitedAreaServiceImpl prohibitedAreaService = new ProhibitedAreaServiceImpl();
        
        // 测试添加禁养区
        ProhibitedAreaDTO newArea = new ProhibitedAreaDTO();
        newArea.setAreaName("测试禁养区");
        newArea.setAreaType(1);
        newArea.setBoundaryCoordinates("[{\"longitude\":119.6463,\"latitude\":26.5871},{\"longitude\":119.6578,\"latitude\":26.5871},{\"longitude\":119.6578,\"latitude\":26.5756},{\"longitude\":119.6463,\"latitude\":26.5756}]");
        newArea.setArea(500000.0);
        newArea.setStatus(1);
        newArea.setRemarks("测试禁养区备注");
        
        Object result = prohibitedAreaService.addProhibitedArea(newArea);
        assertNotNull(result, "添加结果不能为空");
        System.out.println("添加禁养区结果: " + result);
    }
}