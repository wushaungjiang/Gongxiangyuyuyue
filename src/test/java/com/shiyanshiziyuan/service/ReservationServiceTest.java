package com.shiyanshiziyuan.service;

import com.shiyanshiziyuan.dto.ReservationCreateDTO;
import com.shiyanshiziyuan.dto.ReservationVO;
import com.shiyanshiziyuan.entity.Equipment;
import com.shiyanshiziyuan.entity.LabRoom;
import com.shiyanshiziyuan.entity.Reservation;
import com.shiyanshiziyuan.entity.User;
import com.shiyanshiziyuan.repository.EquipmentRepository;
import com.shiyanshiziyuan.repository.LabRoomRepository;
import com.shiyanshiziyuan.repository.ReservationRepository;
import com.shiyanshiziyuan.repository.UserRepository;
import com.shiyanshiziyuan.service.impl.ReservationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 预约服务单元测试
 * 
 * @author deqi1
 * @since 2024-01-01
 */
@DisplayName("预约服务测试")
class ReservationServiceTest {
    
    @Mock
    private ReservationRepository reservationRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private EquipmentRepository equipmentRepository;
    
    @Mock
    private LabRoomRepository labRoomRepository;
    
    @InjectMocks
    private ReservationServiceImpl reservationService;
    
    private User testUser;
    private Equipment testEquipment;
    private LabRoom testLabRoom;
    private Reservation testReservation;
    private ReservationCreateDTO createDTO;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // 初始化测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRealName("测试用户");
        
        // 初始化测试设备
        testEquipment = new Equipment();
        testEquipment.setId(1L);
        testEquipment.setName("测试设备");
        testEquipment.setStatus("正常");
        
        // 初始化测试实验室
        testLabRoom = new LabRoom();
        testLabRoom.setId(1L);
        testLabRoom.setName("测试实验室");
        testLabRoom.setStatus("可用");
        
        // 初始化测试预约
        testReservation = new Reservation();
        testReservation.setId(1L);
        testReservation.setUser(testUser);
        testReservation.setEquipment(testEquipment);
        testReservation.setStartTime(LocalDateTime.now().plusHours(1));
        testReservation.setEndTime(LocalDateTime.now().plusHours(2));
        testReservation.setStatus("待审批");
        
        // 初始化创建DTO
        createDTO = new ReservationCreateDTO();
        createDTO.setUserId(1L);
        createDTO.setEquipmentId(1L);
        createDTO.setStartTime(LocalDateTime.now().plusHours(1));
        createDTO.setEndTime(LocalDateTime.now().plusHours(2));
        createDTO.setPurpose("测试预约");
    }
    
    @Test
    @DisplayName("创建预约 - 成功")
    void testCreateReservation_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(equipmentRepository.findById(1L)).thenReturn(Optional.of(testEquipment));
        when(reservationRepository.countConflictingReservations(any(), any(), any())).thenReturn(0L);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);
        
        // When
        ReservationVO result = reservationService.createReservation(createDTO);
        
        // Then
        assertNotNull(result);
        assertEquals("待审批", result.getStatus());
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }
    
    @Test
    @DisplayName("创建预约 - 时间冲突")
    void testCreateReservation_TimeConflict() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(equipmentRepository.findById(1L)).thenReturn(Optional.of(testEquipment));
        when(reservationRepository.countConflictingReservations(any(), any(), any())).thenReturn(1L);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.createReservation(createDTO);
        });
    }
    
    @Test
    @DisplayName("取消预约 - 成功")
    void testCancelReservation_Success() {
        // Given
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(testReservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);
        
        // When
        reservationService.cancelReservation(1L, 1L, "测试取消");
        
        // Then
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }
    
    @Test
    @DisplayName("取消预约 - 预约不存在")
    void testCancelReservation_NotFound() {
        // Given
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> {
            reservationService.cancelReservation(999L, 1L, "测试取消");
        });
    }
    
    @Test
    @DisplayName("审批预约 - 通过")
    void testApproveReservation_Approve() {
        // Given
        testReservation.setStatus("待审批");
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(testReservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);
        
        // When
        reservationService.approveReservation(1L, 1L, true, "审批通过");
        
        // Then
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }
    
    @Test
    @DisplayName("审批预约 - 拒绝")
    void testApproveReservation_Reject() {
        // Given
        testReservation.setStatus("待审批");
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(testReservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(testReservation);
        
        // When
        reservationService.approveReservation(1L, 1L, false, "审批拒绝");
        
        // Then
        verify(reservationRepository, times(1)).save(any(Reservation.class));
    }
}