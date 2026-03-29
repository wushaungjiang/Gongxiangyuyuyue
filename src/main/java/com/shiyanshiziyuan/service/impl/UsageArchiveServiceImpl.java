package com.shiyanshiziyuan.service.impl;

import com.shiyanshiziyuan.common.PageResult;
import com.shiyanshiziyuan.dto.UsageArchiveDTO;
import com.shiyanshiziyuan.interceptor.entity.UsageArchiveDO;
import com.shiyanshiziyuan.interceptor.entity.UsageRecordDO;
import com.shiyanshiziyuan.repository.UsageArchiveRepository;
import com.shiyanshiziyuan.repository.UsageRecordRepository;
import com.shiyanshiziyuan.service.UsageArchiveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 使用记录归档服务实现
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsageArchiveServiceImpl implements UsageArchiveService {

    private final UsageArchiveRepository archiveRepository;
    private final UsageRecordRepository usageRecordRepository;

    @Override
    @Transactional
    public UsageArchiveDTO createArchive(String archiveName, String archiveType, LocalDate startDate, LocalDate endDate, Long archiverId, String remark) {
        UsageArchiveDO archive = new UsageArchiveDO();
        archive.setArchiveName(archiveName);
        archive.setArchiveType(archiveType);
        archive.setStartDate(startDate);
        archive.setEndDate(endDate);
        archive.setRecordCount(0); // 初始记录数为0
        archive.setStatus("PENDING"); // 待归档
        archive.setRemark(remark);
        archive.setArchiverId(archiverId);
        archive.setCreateTime(LocalDateTime.now());
        archive.setUpdateTime(LocalDateTime.now());
        
        archive = archiveRepository.save(archive);
        
        log.info("创建归档记录：{}", archive.getArchiveName());
        return convertToDTO(archive);
    }

    @Transactional
    public void executeArchive(Long id) {
        UsageArchiveDO archive = archiveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("归档记录不存在"));
        
        if (!"PENDING".equals(archive.getStatus())) {
            throw new RuntimeException("该归档任务已执行");
        }
        
        // 执行归档逻辑：将符合条件的使用记录标记为已归档
        Specification<UsageRecordDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (archive.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createTime"), archive.getStartDate().atStartOfDay()));
            }
            if (archive.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createTime"), archive.getEndDate().atTime(23, 59, 59)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        List<UsageRecordDO> records = usageRecordRepository.findAll(spec);
        archive.setRecordCount(records.size());
        archive.setStatus("COMPLETED");
        archive.setArchiveTime(LocalDateTime.now());
        archive.setUpdateTime(LocalDateTime.now());
        
        archiveRepository.save(archive);
        log.info("执行归档完成，归档记录数：{}", records.size());
    }

    @Override
    @Transactional
    public void archiveRecords(List<Long> recordIds) {
        // 批量归档使用记录
        if (recordIds == null || recordIds.isEmpty()) {
            return;
        }
        
        List<UsageRecordDO> records = usageRecordRepository.findAllById(recordIds);
        records.forEach(record -> {
            record.setArchived(true);
            record.setArchiveTime(LocalDateTime.now());
        });
        
        usageRecordRepository.saveAll(records);
        log.info("归档使用记录完成，记录数：{}", records.size());
    }

    @Override
    public UsageArchiveDTO getById(Long id) {
        UsageArchiveDO archive = archiveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("归档记录不存在"));
        return convertToDTO(archive);
    }

    @Override
    public PageResult<UsageArchiveDTO> listArchiveRecords(String resourceType, String startTime, String endTime, Integer pageNum, Integer pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createTime"));
        
        Specification<UsageArchiveDO> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (resourceType != null && !resourceType.isEmpty()) {
                predicates.add(cb.equal(root.get("archiveType"), resourceType));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<UsageArchiveDO> pageResult = archiveRepository.findAll(spec, pageable);
        
        List<UsageArchiveDTO> list = pageResult.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(pageResult.getTotalElements(), pageResult.getTotalPages(), list);
    }

    @Override
    @Transactional
    public void deleteArchive(Long id) {
        UsageArchiveDO archive = archiveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("归档记录不存在"));
        
        archiveRepository.delete(archive);
        log.info("删除归档记录：{}", archive.getArchiveName());
    }
    
    private UsageArchiveDTO convertToDTO(UsageArchiveDO archive) {
        UsageArchiveDTO dto = new UsageArchiveDTO();
        dto.setId(archive.getId());
        dto.setArchiveName(archive.getArchiveName());
        dto.setArchiveType(archive.getArchiveType());
        dto.setStartDate(archive.getStartDate());
        dto.setEndDate(archive.getEndDate());
        dto.setRecordCount(archive.getRecordCount());
        dto.setStatus(archive.getStatus());
        dto.setArchiveTime(archive.getArchiveTime());
        dto.setRemark(archive.getRemark());
        dto.setCreateTime(archive.getCreateTime());
        dto.setUpdateTime(archive.getUpdateTime());
        return dto;
    }
}