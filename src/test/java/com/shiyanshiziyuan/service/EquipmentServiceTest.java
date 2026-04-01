package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.EquipmentCreateDTO;
import com.shiyanshiziyuan.dto.EquipmentQueryDTO;
import com.shiyanshiziyuan.dto.EquipmentUpdateDTO;
import com.shiyanshiziyuan.dto.EquipmentVO;
import com.shiyanshiziyuan.entity.Equipment;
import com.shiyanshiziyuan.repository.EquipmentRepository;
import com.shiyanshiziyuan.service.impl.EquipmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 设备服务单元测试
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@DisplayName("设备服务测试")
class EquipmentServiceTest {
    
    @Mock
    private EquipmentRepository equipmentRepository;
    
    @InjectMocks
    private EquipmentServiceImpl equipmentService;
    
    private Equipment testEquipment;
    private EquipmentCreateDTO createDTO;
    private EquipmentUpdateDTO updateDTO;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // 初始化测试设备
        testEquipment = new Equipment();
        testEquipment.setId(1L);
        testEquipment.setName("测试设备");
        testEquipment.setModel("TEST-001");
        testEquipment.setBrand("测试品牌");
        testEquipment.setStatus("正常");
        testEquipment.setPrice(new BigDecimal("10000.00"));
        
        // 初始化创建DTO
        createDTO = new EquipmentCreateDTO();
        createDTO.setName("新设备");
        createDTO.setModel("NEW-001");
        createDTO.setBrand("新品牌");
        createDTO.setPrice(new BigDecimal("20000.00"));
        
        // 初始化更新DTO
        updateDTO = new EquipmentUpdateDTO();
        updateDTO.setName("更新设备");
        updateDTO.setModel("UPDATE-001");
    }
    
    @Test
    @DisplayName("创建设备 - 成功")
    void testCreateEquipment_Success() {
        // Given
        when(equipmentRepository.save(any(Equipment.class))).thenReturn(testEquipment);
        
        // When
        EquipmentVO result = equipmentService.createEquipment(createDTO);
        
        // Then
        assertNotNull(result);
        assertEquals("测试设备", result.getName());
        verify(equipmentRepository, times(1)).save(any(Equipment.class));
    }
    
    @Test
    @DisplayName("查询设备详情 - 成功")
    void testGetEquipmentById_Success() {
        // Given
        when(equipmentRepository.findById(1L)).thenReturn(Optional.of(testEquipment));
        
        // When
        EquipmentVO result = equipmentService.getEquipmentById(1L);
        
        // Then
        assertNotNull(result);
        assertEquals("测试设备", result.getName());
        verify(equipmentRepository, times(1)).findById(1L);
    }
    
    @Test
    @DisplayName("查询设备详情 - 设备不存在")
    void testGetEquipmentById_NotFound() {
        // Given
        when(equipmentRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            equipmentService.getEquipmentById(999L);
        });
    }
    
    @Test
    @DisplayName("分页查询设备列表 - 成功")
    void testGetEquipmentList_Success() {
        // Given
        EquipmentQueryDTO queryDTO = new EquipmentQueryDTO();
        queryDTO.setPage(0);
        queryDTO.setSize(10);
        
        Page<Equipment> equipmentPage = new PageImpl<>(
            Arrays.asList(testEquipment),
            PageRequest.of(0, 10),
            1
        );
        
        when(equipmentRepository.findAll(any(Pageable.class))).thenReturn(equipmentPage);
        
        // When
        Page<EquipmentVO> result = equipmentService.getEquipmentList(queryDTO);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
    }
    
    @Test
    @DisplayName("更新设备信息 - 成功")
    void testUpdateEquipment_Success() {
        // Given
        when(equipmentRepository.findById(1L)).thenReturn(Optional.of(testEquipment));
        when(equipmentRepository.save(any(Equipment.class))).thenReturn(testEquipment);
        
        // When
        EquipmentVO result = equipmentService.updateEquipment(1L, updateDTO);
        
        // Then
        assertNotNull(result);
        verify(equipmentRepository, times(1)).findById(1L);
        verify(equipmentRepository, times(1)).save(any(Equipment.class));
    }
    
    @Test
    @DisplayName("删除设备 - 成功")
    void testDeleteEquipment_Success() {
        // Given
        when(equipmentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(equipmentRepository).deleteById(1L);
        
        // When
        equipmentService.deleteEquipment(1L);
        
        // Then
        verify(equipmentRepository, times(1)).existsById(1L);
        verify(equipmentRepository, times(1)).deleteById(1L);
    }
    
    @Test
    @DisplayName("删除设备 - 设备不存在")
    void testDeleteEquipment_NotFound() {
        // Given
        when(equipmentRepository.existsById(999L)).thenReturn(false);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            equipmentService.deleteEquipment(999L);
        });
    }
}