//package com.example.main.serviceTest;
//
//import com.example.main.Excepction.ResourceNotFound;
//import com.example.main.entity.VillageProblem;
//import com.example.main.payload.VillageProblemDto;
//import com.example.main.reposetry.VillageProblemRepository;
//import com.example.main.service.VillageProblemServiceImpl;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.modelmapper.ModelMapper;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.context.SecurityContextImpl;
//
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class VillageProblemServiceImplTest {
//
//    @Mock
//    private VillageProblemRepository villageProblemRepository;
//
//    @Mock
//    private ModelMapper mapper;
//
//    @Mock
//    private Authentication authentication;
//
//    @InjectMocks
//    private VillageProblemServiceImpl villageProblemService;
//
//    private VillageProblem villageProblem;
//    private VillageProblemDto villageProblemDto;
//
//    @BeforeEach
//    void setUp() {
//        villageProblem = new VillageProblem();
//        villageProblemDto = new VillageProblemDto();
//    }
//
//    @AfterEach
//    void cleanUp() {
//        SecurityContextHolder.clearContext();
//    }
//
//    @Test
//    void createVillageProblem_Success() {
//
//        Authentication auth =
//                new UsernamePasswordAuthenticationToken("testuser", "password");
//
//        SecurityContextHolder.setContext(new SecurityContextImpl(auth));
//
//        when(mapper.map(villageProblemDto, VillageProblem.class))
//                .thenReturn(villageProblem);
//
//        when(villageProblemRepository.save(any(VillageProblem.class)))
//                .thenReturn(villageProblem);
//
//        when(mapper.map(villageProblem, VillageProblemDto.class))
//                .thenReturn(villageProblemDto);
//
//        VillageProblemDto result =
//                villageProblemService.createVillageProblem(villageProblemDto);
//
//        assertNotNull(result);
//        assertEquals("testuser", villageProblem.getReportedBy());
//        assertEquals("PENDING", villageProblem.getStatus());
//        assertNotNull(villageProblem.getCreatedAt());
//
//        verify(villageProblemRepository).save(villageProblem);
//    }
//
//    @Test
//    void createVillageProblem_UnauthenticatedUser() {
//
//        SecurityContextHolder.clearContext();
//
//        assertThrows(IllegalStateException.class, () ->
//                villageProblemService.createVillageProblem(villageProblemDto));
//
//        verify(villageProblemRepository, never()).save(any());
//    }
//
//    @Test
//    void getAllVillageProblems_Success() {
//
//        when(villageProblemRepository.findAll())
//                .thenReturn(List.of(villageProblem));
//
//        when(mapper.map(villageProblem, VillageProblemDto.class))
//                .thenReturn(villageProblemDto);
//
//        List<VillageProblemDto> result =
//                villageProblemService.getAllVillageProblems();
//
//        assertEquals(1, result.size());
//        verify(villageProblemRepository).findAll();
//    }
//
//    @Test
//    void getAllVillageProblems_EmptyList() {
//
//        when(villageProblemRepository.findAll())
//                .thenReturn(List.of());
//
//        List<VillageProblemDto> result =
//                villageProblemService.getAllVillageProblems();
//
//        assertTrue(result.isEmpty());
//    }
//
//    @Test
//    void getVillageProblemById_Success() {
//
//        long id = 1L;
//        String username = "testuser";
//
//        when(villageProblemRepository.findByIdAndReportedBy(id, username))
//                .thenReturn(Optional.of(villageProblem));
//
//        when(mapper.map(villageProblem, VillageProblemDto.class))
//                .thenReturn(villageProblemDto);
//
//        VillageProblemDto result =
//                villageProblemService.getVillageProblemById(id, username);
//
//        assertNotNull(result);
//        verify(villageProblemRepository).findByIdAndReportedBy(id, username);
//    }
//
//    @Test
//    void getVillageProblemById_NotFound() {
//
//        long id = 100L;
//
//        when(villageProblemRepository.findByIdAndReportedBy(id, "testuser"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(ResourceNotFound.class, () ->
//                villageProblemService.getVillageProblemById(id, "testuser"));
//    }
//
//    @Test
//    void updateVillageProblem_Success() {
//
//        long id = 1L;
//
//        villageProblemDto.setTitle("Updated Problem");
//        villageProblemDto.setDescription("Updated description");
//        villageProblemDto.setCategory("Road");
//        villageProblemDto.setLocation("Village");
//        villageProblemDto.setPriority("HIGH");
//
//        when(villageProblemRepository.findById(id))
//                .thenReturn(Optional.of(villageProblem));
//
//        when(villageProblemRepository.save(villageProblem))
//                .thenReturn(villageProblem);
//
//        when(mapper.map(villageProblem, VillageProblemDto.class))
//                .thenReturn(villageProblemDto);
//
//        VillageProblemDto result =
//                villageProblemService.updateVillageProblem(villageProblemDto, id);
//
//        assertNotNull(result);
//        assertEquals("Updated Problem", villageProblem.getTitle());
//        assertEquals("Updated description", villageProblem.getDescription());
//        assertEquals("Road", villageProblem.getCategory());
//        assertEquals("Village", villageProblem.getLocation());
//        assertEquals("HIGH", villageProblem.getPriority());
//
//        verify(villageProblemRepository).save(villageProblem);
//    }
//
//    @Test
//    void updateVillageProblem_ResolvedStatus() {
//
//        long id = 1L;
//        villageProblemDto.setStatus("RESOLVED");
//
//        when(villageProblemRepository.findById(id))
//                .thenReturn(Optional.of(villageProblem));
//
//        when(villageProblemRepository.save(villageProblem))
//                .thenReturn(villageProblem);
//
//        when(mapper.map(villageProblem, VillageProblemDto.class))
//                .thenReturn(villageProblemDto);
//
//        villageProblemService.updateVillageProblem(villageProblemDto, id);
//
//        assertEquals("RESOLVED", villageProblem.getStatus());
//        assertNotNull(villageProblem.getResolvedAt());
//    }
//
//    @Test
//    void updateVillageProblem_NotFound() {
//
//        long id = 100L;
//
//        when(villageProblemRepository.findById(id))
//                .thenReturn(Optional.empty());
//
//        assertThrows(ResourceNotFound.class, () ->
//                villageProblemService.updateVillageProblem(villageProblemDto, id));
//
//        verify(villageProblemRepository, never()).save(any());
//    }
//
//    @Test
//    void deleteVillageProblem_Success() {
//
//        long id = 1L;
//
//        when(villageProblemRepository.findById(id))
//                .thenReturn(Optional.of(villageProblem));
//
//        assertDoesNotThrow(() ->
//                villageProblemService.deleteVillageProblem(id));
//
//        verify(villageProblemRepository).delete(villageProblem);
//    }
//
//    @Test
//    void deleteVillageProblem_NotFound() {
//
//        long id = 100L;
//
//        when(villageProblemRepository.findById(id))
//                .thenReturn(Optional.empty());
//
//        assertThrows(ResourceNotFound.class, () ->
//                villageProblemService.deleteVillageProblem(id));
//
//        verify(villageProblemRepository, never()).delete(any());
//    }
//
//    @Test
//    void getMyVillageProblems_Success() {
//
//        String username = "testuser";
//
//        when(villageProblemRepository.findByReportedBy(username))
//                .thenReturn(List.of(villageProblem));
//
//        when(mapper.map(villageProblem, VillageProblemDto.class))
//                .thenReturn(villageProblemDto);
//
//        List<VillageProblemDto> result =
//                villageProblemService.getMyVillageProblems(username);
//
//        assertEquals(1, result.size());
//        verify(villageProblemRepository).findByReportedBy(username);
//    }
//
//    @Test
//    void getMyVillageProblems_EmptyList() {
//
//        when(villageProblemRepository.findByReportedBy("testuser"))
//                .thenReturn(List.of());
//
//        List<VillageProblemDto> result =
//                villageProblemService.getMyVillageProblems("testuser");
//
//        assertTrue(result.isEmpty());
//    }
//
//    @Test
//    void getTotalProblems_Success() {
//
//        when(villageProblemRepository.count()).thenReturn(10L);
//
//        long result = villageProblemService.getTotalProblems();
//
//        assertEquals(10L, result);
//    }
//
//    @Test
//    void getPendingProblems_Success() {
//
//        when(villageProblemRepository.countByStatus("PENDING"))
//                .thenReturn(5L);
//
//        long result = villageProblemService.getPendingProblems("ignored");
//
//        assertEquals(5L, result);
//    }
//
//    @Test
//    void getResolvedProblems_Success() {
//
//        when(villageProblemRepository.countByStatus("RESOLVED"))
//                .thenReturn(3L);
//
//        long result = villageProblemService.getResolvedProblems("ignored");
//
//        assertEquals(3L, result);
//    }
//}
