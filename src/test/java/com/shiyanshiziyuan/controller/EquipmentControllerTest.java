package com.shiyanshiziyuan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiyanshiziyuan.dto.EquipmentCreateDTO;
import com.shiyanshiziyuan.dto.EquipmentQueryDTO;
import com.shiyanshiziyuan.dto.EquipmentVO;
import com.shiyanshiziyuan.service.EquipmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 设备控制器单元测试
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@DisplayName("设备控制器测试")
@WebMvcTest(EquipmentController.class)
class EquipmentControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @MockBean
    private EquipmentService equipmentService;
    
    private EquipmentVO testEquipmentVO;
    private EquipmentCreateDTO createDTO;
    
    @BeforeEach
    void setUp() {
        // 初始化测试设备VO
        testEquipmentVO = new EquipmentVO();
        testEquipmentVO.setId(1L);
        testEquipmentVO.setName("测试设备");
        testEquipmentVO.setModel("TEST-001");
        testEquipmentVO.setBrand("测试品牌");
        testEquipmentVO.setPrice(new BigDecimal("10000.00"));
        
        // 初始化创建DTO
        createDTO = new EquipmentCreateDTO();
        createDTO.setName("新设备");
        createDTO.setModel("NEW-001");
        createDTO.setBrand("新品牌");
        createDTO.setPrice(new BigDecimal("20000.00"));
    }
    
    @Test
    @DisplayName("创建设备 - 成功")
    void testCreateEquipment_Success() throws Exception {
        // Given
        when(equipmentService.createEquipment(any(EquipmentCreateDTO.class))).thenReturn(testEquipmentVO);
        
        // When & Then
        mockMvc.perform(post("/api/equipment")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("测试设备"));
    }
    
    @Test
    @DisplayName("查询设备详情 - 成功")
    void testGetEquipmentById_Success() throws Exception {
        // Given
        when(equipmentService.getEquipmentById(1L)).thenReturn(testEquipmentVO);
        
        // When & Then
        mockMvc.perform(get("/api/equipment/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("测试设备"));
    }
    
    @Test
    @DisplayName("分页查询设备列表 - 成功")
    void testGetEquipmentList_Success() throws Exception {
        // Given
        EquipmentQueryDTO queryDTO = new EquipmentQueryDTO();
        queryDTO.setPage(0);
        queryDTO.setSize(10);
        
        Page<EquipmentVO> equipmentPage = new PageImpl<>(
            Arrays.asList(testEquipmentVO),
            PageRequest.of(0, 10),
            1
        );
        
        when(equipmentService.getEquipmentList(any(EquipmentQueryDTO.class))).thenReturn(equipmentPage);
        
        // When & Then
        mockMvc.perform(get("/api/equipment/list")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("测试设备"));
    }
    
    @Test
    @DisplayName("更新设备信息 - 成功")
    void testUpdateEquipment_Success() throws Exception {
        // Given
        when(equipmentService.updateEquipment(any(Long.class), any())).thenReturn(testEquipmentVO);
        
        // When & Then
        mockMvc.perform(put("/api/equipment/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("测试设备"));
    }
    
    @Test
    @DisplayName("删除设备 - 成功")
    void testDeleteEquipment_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/equipment/1"))
                .andExpect(status().isOk());
    }
}