package com.fjnd.aquaculture.marine.supervision.controller;

import com.fjnd.aquaculture.common.entity.Result;
import com.fjnd.aquaculture.marine.supervision.entity.IllegalBreeding;
import com.fjnd.aquaculture.marine.supervision.service.IllegalBreedingService;
import com.fjnd.aquaculture.marine.supervision.entity.vo.IllegalBreedingQueryVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 违规养殖识别Controller
 */
@Api(tags = "违规养殖识别")
@RestController
@RequestMapping("/marine-supervision/illegal-breeding")
public class IllegalBreedingController {

    @Autowired
    private IllegalBreedingService illegalBreedingService;

    /**
     * 卫星影像AI识别违规养殖
     */
    @ApiOperation("卫星影像AI识别违规养殖")
    @PostMapping("/recognize/satellite")
    public Result<Boolean> recognizeBySatelliteImage(@RequestBody Map<String, String> request) {
        String imageUrl = request.get("imageUrl");
        Boolean result = illegalBreedingService.recognizeBySatelliteImage(imageUrl);
        return Result.success(result);
    }

    /**
     * 无人机航拍识别违规养殖
     */
    @ApiOperation("无人机航拍识别违规养殖")
    @PostMapping("/recognize/drone")
    public Result<Boolean> recognizeByDroneImage(@RequestBody Map<String, String> request) {
        String imageUrl = request.get("imageUrl");
        Boolean result = illegalBreedingService.recognizeByDroneImage(imageUrl);
        return Result.success(result);
    }

    /**
     * 养殖密度超限预警
     */
    @ApiOperation("养殖密度超限预警")
    @GetMapping("/warn/density")
    public Result<List<IllegalBreeding>> densityExceedWarn() {
        List<IllegalBreeding> result = illegalBreedingService.densityExceedWarn();
        return Result.success(result);
    }

    /**
     * 海漂垃圾清理调度
     */
    @ApiOperation("海漂垃圾清理调度")
    @PostMapping("/dispatch/sea-trash")
    public Result<Boolean> seaTrashCleaningDispatch() {
        Boolean result = illegalBreedingService.seaTrashCleaningDispatch();
        return Result.success(result);
    }

    /**
     * 尾水排放监测
     */
    @ApiOperation("尾水排放监测")
    @GetMapping("/monitor/tail-water")
    public Result<Boolean> tailWaterDischargeMonitor() {
        Boolean result = illegalBreedingService.tailWaterDischargeMonitor();
        return Result.success(result);
    }

    /**
     * 查询违规养殖列表
     */
    @ApiOperation("查询违规养殖列表")
    @GetMapping("/list")
    public Result<IPage<IllegalBreeding>> listIllegalBreeding(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            IllegalBreedingQueryVO queryVO) {
        Page<IllegalBreeding> page = new Page<>(pageNum, pageSize);
        IPage<IllegalBreeding> result = illegalBreedingService.listIllegalBreeding(page, queryVO);
        return Result.success(result);
    }

    /**
     * 获取违规养殖详情
     */
    @ApiOperation("获取违规养殖详情")
    @GetMapping("/{id}")
    public Result<IllegalBreeding> getIllegalBreeding(@PathVariable Long id) {
        IllegalBreeding result = illegalBreedingService.getById(id);
        return Result.success(result);
    }

    /**
     * 更新违规养殖处理状态
     */
    @ApiOperation("更新违规养殖处理状态")
    @PutMapping("/{id}/handle-status")
    public Result<Boolean> updateHandleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer handleStatus = request.get("handleStatus");
        IllegalBreeding illegalBreeding = illegalBreedingService.getById(id);
        if (illegalBreeding != null) {
            illegalBreeding.setHandleStatus(handleStatus);
            if (handleStatus == 2 || handleStatus == 3) {
                illegalBreeding.setHandleTime(java.time.LocalDateTime.now());
            }
            illegalBreedingService.updateById(illegalBreeding);
        }
        return Result.success(true);
    }
}
