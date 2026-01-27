package com.fjnd.aquaculture.traceability.service.impl;

import com.fjnd.aquaculture.traceability.entity.ProductTraceability;
import com.fjnd.aquaculture.traceability.mapper.ProductTraceabilityMapper;
import com.fjnd.aquaculture.traceability.service.ProductTraceabilityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 产品溯源服务实现类
 */
@Service
public class ProductTraceabilityServiceImpl extends ServiceImpl<ProductTraceabilityMapper, ProductTraceability>
        implements ProductTraceabilityService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ProductTraceabilityMapper productTraceabilityMapper;

    private static final String TRACEABILITY_CACHE_KEY_PREFIX = "traceability:product:code:";
    private static final long TRACEABILITY_CACHE_EXPIRE = 24; // 24 hours

    @Override
    public ProductTraceability getByTraceabilityCode(String traceabilityCode) {
        // Try to get from Redis cache first
        String cacheKey = TRACEABILITY_CACHE_KEY_PREFIX + traceabilityCode;
        ProductTraceability traceability = (ProductTraceability) redisTemplate.opsForValue().get(cacheKey);
        if (traceability != null) {
            return traceability;
        }

        // If not in cache, get from database
        traceability = productTraceabilityMapper.selectByTraceabilityCode(traceabilityCode);

        // Cache the result
        if (traceability != null) {
            redisTemplate.opsForValue().set(cacheKey, traceability, TRACEABILITY_CACHE_EXPIRE, TimeUnit.HOURS);
        }

        return traceability;
    }

    @Override
    public ProductTraceability getByBatchNumber(String batchNumber) {
        // Get from database by batch number
        return productTraceabilityMapper.selectByBatchNumber(batchNumber);
    }

    @Override
    public List<ProductTraceability> getByFarmId(Long farmId) {
        // Get from database by farm ID
        return productTraceabilityMapper.selectByFarmId(farmId);
    }

    @Override
    public Boolean updateStatus(Long id, Integer status) {
        // Update status in database
        int result = productTraceabilityMapper.updateStatus(id, status);

        // If update was successful, invalidate cache for this traceability record
        if (result > 0) {
            ProductTraceability traceability = this.getById(id);
            if (traceability != null && traceability.getTraceabilityCode() != null) {
                String cacheKey = TRACEABILITY_CACHE_KEY_PREFIX + traceability.getTraceabilityCode();
                redisTemplate.delete(cacheKey);
            }
        }

        return result > 0;
    }

    @Override
    public ProductTraceability createTraceability(ProductTraceability traceability) {
        // Generate traceability code if not provided
        if (traceability.getTraceabilityCode() == null || traceability.getTraceabilityCode().isEmpty()) {
            traceability.setTraceabilityCode(generateTraceabilityCode(traceability));
        }

        // Save to database
        this.save(traceability);

        return traceability;
    }

    @Override
    public Boolean updateLogisticsInfo(Long id, String logisticsInfo) {
        // Update logistics info in database
        int result = productTraceabilityMapper.updateLogisticsInfo(id, logisticsInfo);

        // If update was successful, invalidate cache for this traceability record
        if (result > 0) {
            ProductTraceability traceability = this.getById(id);
            if (traceability != null && traceability.getTraceabilityCode() != null) {
                String cacheKey = TRACEABILITY_CACHE_KEY_PREFIX + traceability.getTraceabilityCode();
                redisTemplate.delete(cacheKey);
            }
        }

        return result > 0;
    }

    @Override
    public String generateTraceabilityCode(ProductTraceability traceability) {
        // Generate a unique traceability code using UUID and current timestamp
        // Format: FJND-[8 chars UUID]-[yyMMddHHmmss]
        String uuidPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        String timePart = String.format("%tY%<tm%<td%<tH%<tM%<tS", LocalDateTime.now());
        return "FJND-" + uuidPart + "-" + timePart;
    }
}
