package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.interceptor.entity.OperationLogDO;
import com.shiyanshiziyuan.repository.OperationLogRepository;
import com.shiyanshiziyuan.service.OperationLogService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 操作日志服务实现
 */
@Service
public class OperationLogServiceImpl implements OperationLogService {
    
    @Autowired
    private OperationLogRepository operationLogRepository;
    
    @Override
    @Transactional
    public void log(Long userId, String username, String operationType, String operationDesc,
                    String method, String requestUrl, String requestParams,
                    String responseResult, String ip, Integer status, String errorMsg, Long duration) {
        OperationLogDO log = new OperationLogDO();
        log.setUserId(userId);
        log.setUserName(username);
        log.setOperationType(operationType);
        log.setOperationDesc(operationDesc);
        log.setRequestMethod(method);
        log.setRequestUrl(requestUrl);
        log.setRequestParams(requestParams);
        log.setResponseResult(responseResult);
        log.setIp(ip);
        log.setStatus(status != null ? String.valueOf(status) : "0");
        log.setErrorMsg(errorMsg);
        log.setExecuteTime(duration != null ? duration.intValue() : 0);
        log.setCreateTime(LocalDateTime.now());
        
        operationLogRepository.save(log);
    }
    
    @Override
    public Page<OperationLogDO> getOperationLogList(String username, String operationType, String module,
                                                      LocalDateTime startTime, LocalDateTime endTime,
                                                      Pageable pageable) {
        Specification<OperationLogDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (StringUtils.hasText(username)) {
                predicates.add(cb.like(root.get("userName"), "%" + username + "%"));
            }
            
            if (StringUtils.hasText(operationType)) {
                predicates.add(cb.equal(root.get("operationType"), operationType));
            }
            
            if (StringUtils.hasText(module)) {
                predicates.add(cb.equal(root.get("module"), module));
            }
            
            if (startTime != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createTime"), startTime));
            }
            
            if (endTime != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createTime"), endTime));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        return operationLogRepository.findAll(spec, pageable);
    }
    
    @Override
    public OperationLogDO getOperationLogById(Long id) {
        return operationLogRepository.findById(id).orElse(null);
    }
    
    @Override
    @Transactional
    public void deleteOperationLog(Long id) {
        operationLogRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void batchDeleteOperationLogs(Long[] ids) {
        for (Long id : ids) {
            operationLogRepository.deleteById(id);
        }
    }
}