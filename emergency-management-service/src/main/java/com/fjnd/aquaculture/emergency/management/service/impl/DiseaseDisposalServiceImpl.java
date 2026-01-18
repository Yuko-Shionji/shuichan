package com.fjnd.aquaculture.emergency.management.service.impl;

import com.fjnd.aquaculture.emergency.management.entity.DiseaseDisposal;
import com.fjnd.aquaculture.emergency.management.mapper.DiseaseDisposalMapper;
import com.fjnd.aquaculture.emergency.management.service.DiseaseDisposalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 病害处置服务实现类
 */
@Service
public class DiseaseDisposalServiceImpl extends ServiceImpl<DiseaseDisposalMapper, DiseaseDisposal> implements DiseaseDisposalService {

    private static final Logger log = LoggerFactory.getLogger(DiseaseDisposalServiceImpl.class);

    @Autowired
    private DiseaseDisposalMapper diseaseDisposalMapper;

    /**
     * 创建病害处置记录
     */
    @Override
    public Long createDiseaseDisposal(DiseaseDisposal diseaseDisposal) {
        try {
            diseaseDisposal.setDisposalTime(LocalDateTime.now());
            diseaseDisposal.setCreateTime(LocalDateTime.now());
            this.save(diseaseDisposal);
            log.info("创建病害处置记录成功: id={}, diseaseType={}", diseaseDisposal.getId(), diseaseDisposal.getDiseaseType());
            return diseaseDisposal.getId();
        } catch (Exception e) {
            log.error("创建病害处置记录失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 获取病害处置记录详情
     */
    @Override
    public DiseaseDisposal getDiseaseDisposal(Long id) {
        return this.getById(id);
    }

    /**
     * 更新病害处置记录
     */
    @Override
    public Boolean updateDiseaseDisposal(DiseaseDisposal diseaseDisposal) {
        try {
            diseaseDisposal.setUpdateTime(LocalDateTime.now());
            this.updateById(diseaseDisposal);
            log.info("更新病害处置记录成功: id={}", diseaseDisposal.getId());
            return true;
        } catch (Exception e) {
            log.error("更新病害处置记录失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 查询病害处置记录列表
     */
    @Override
    public List<DiseaseDisposal> listDiseaseDisposals(Map<String, Object> params) {
        // 简化实现，实际应该根据params构建查询条件
        return this.list();
    }

    /**
     * 获取病害处置建议
     */
    @Override
    public Map<String, Object> getDiseaseDisposalSuggestions(String diseaseType) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Map<String, String>> suggestionsMap = getDiseaseSuggestionsMap();
        
        Map<String, String> suggestion = suggestionsMap.get(diseaseType);
        if (suggestion != null) {
            result.put("success", true);
            result.put("suggestion", suggestion);
        } else {
            result.put("success", false);
            result.put("message", "未找到对应病害类型的处置建议");
        }
        
        return result;
    }

    /**
     * 获取病害处置建议映射
     * 这里可以从数据库或配置文件中读取，目前简化为硬编码
     */
    private Map<String, Map<String, String>> getDiseaseSuggestionsMap() {
        Map<String, Map<String, String>> suggestionsMap = new HashMap<>();
        
        // 大黄鱼白点病处置建议
        Map<String, String> whiteSpotSuggestion = new HashMap<>();
        whiteSpotSuggestion.put("diseaseName", "大黄鱼白点病");
        whiteSpotSuggestion.put("symptoms", "鱼体表面出现白色小点，严重时布满全身，鱼体消瘦，游动缓慢");
        whiteSpotSuggestion.put("treatment", "1. 升高水温至28-30°C；2. 使用硫酸铜+硫酸亚铁合剂(5:2)0.7ppm全池泼洒；3. 加强换水，保持水质清新");
        whiteSpotSuggestion.put("prevention", "1. 定期消毒水体；2. 控制养殖密度；3. 避免水温剧烈变化");
        suggestionsMap.put("yellowcroaker_white_spot", whiteSpotSuggestion);
        
        // 对虾白斑病处置建议
        Map<String, String> whiteSpotSyndromeSuggestion = new HashMap<>();
        whiteSpotSyndromeSuggestion.put("diseaseName", "对虾白斑病");
        whiteSpotSyndromeSuggestion.put("symptoms", "对虾甲壳上出现白色斑点，摄食量下降，游动异常");
        whiteSpotSyndromeSuggestion.put("treatment", "1. 立即隔离病虾；2. 全池泼洒聚维酮碘1ppm；3. 投喂添加免疫增强剂的饲料");
        whiteSpotSyndromeSuggestion.put("prevention", "1. 严格苗种检疫；2. 定期检测水质；3. 合理投喂，增强对虾免疫力");
        suggestionsMap.put("shrimp_white_spot_syndrome", whiteSpotSyndromeSuggestion);
        
        // 鲍鱼溃疡病处置建议
        Map<String, String> ulcerDiseaseSuggestion = new HashMap<>();
        ulcerDiseaseSuggestion.put("diseaseName", "鲍鱼溃疡病");
        ulcerDiseaseSuggestion.put("symptoms", "鲍鱼软体部出现溃疡，严重时穿孔，活力下降");
        ulcerDiseaseSuggestion.put("treatment", "1. 用3-5ppm的聚维酮碘药浴15-20分钟；2. 全池泼洒抗生素(如土霉素)1-2ppm；3. 改善养殖环境，增加溶氧");
        ulcerDiseaseSuggestion.put("prevention", "1. 定期清理养殖池；2. 避免机械损伤；3. 控制养殖密度");
        suggestionsMap.put("abalone_ulcer_disease", ulcerDiseaseSuggestion);
        
        return suggestionsMap;
    }
}
