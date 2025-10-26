package fr.dawan.projetlibre.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;

import fr.dawan.projetlibre.dtos.PrescriptionDetailDto;
import fr.dawan.projetlibre.entities.Consultation;
import fr.dawan.projetlibre.entities.Medicament;
import fr.dawan.projetlibre.entities.Prescription;
import fr.dawan.projetlibre.entities.PrescriptionKey;
import fr.dawan.projetlibre.exceptions.NotFoundException;
import fr.dawan.projetlibre.mappers.IMapper;
import fr.dawan.projetlibre.repositories.PrescriptionRepository;

/**
 * Tests unitaires pour PrescriptionServiceImpl.
 * 
 * Cette classe teste toutes les fonctionnalités du service de prescription
 * incluant la gestion des clés composites et le remplacement en masse des prescriptions.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests du service Prescription")
class PrescriptionServiceImplTest {

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private IMapper<Prescription, PrescriptionDetailDto> prescriptionMapper;

    @InjectMocks
    private PrescriptionServiceImpl prescriptionService;

    private Prescription prescription;
    private PrescriptionDetailDto prescriptionDetailDto;
    private PrescriptionKey prescriptionKey;
    private Consultation consultation;
    private Medicament medicament;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        // Initialisation des entités de base
        consultation = new Consultation();
        consultation.setNumero(1);

        medicament = new Medicament();
        medicament.setCode("PARA500");
        medicament.setLibelle("Paracétamol 500mg");

        // Initialisation de la clé composite
        prescriptionKey = new PrescriptionKey();
        prescriptionKey.setConsultationNumero(1);
        prescriptionKey.setMedicamentCode("PARA500");

        // Initialisation de la prescription
        prescription = new Prescription();
        prescription.setId(prescriptionKey);
        prescription.setConsultation(consultation);
        prescription.setMedicament(medicament);
        prescription.setNombrePrises(3);

        // Initialisation du DTO
        prescriptionDetailDto = new PrescriptionDetailDto();
        prescriptionDetailDto.setNumeroConsultation(1);
        prescriptionDetailDto.setMedicamentCode("PARA500");
        prescriptionDetailDto.setMedicamentLibelle("Paracétamol 500mg");
        prescriptionDetailDto.setNombrePrises(3);

        pageable = PageRequest.of(0, 10);
    }

    @Test
    @DisplayName("Doit récupérer toutes les prescriptions")
    void testReadAll() {
        // Given
        List<Prescription> prescriptions = List.of(prescription);
        List<PrescriptionDetailDto> prescriptionDtos = List.of(prescriptionDetailDto);
        
        when(prescriptionRepository.findAll()).thenReturn(prescriptions);
        when(prescriptionMapper.toDtos(prescriptions)).thenReturn(prescriptionDtos);

        // When
        Collection<PrescriptionDetailDto> result = prescriptionService.readAll();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(prescriptionDetailDto));
        
        verify(prescriptionRepository).findAll();
        verify(prescriptionMapper).toDtos(prescriptions);
    }

    @Test
    @DisplayName("Doit récupérer une prescription par sa clé composite")
    void testRead() {
        // Given
        when(prescriptionRepository.findById(prescriptionKey)).thenReturn(Optional.of(prescription));
        when(prescriptionMapper.toDto(prescription)).thenReturn(prescriptionDetailDto);

        // When
        PrescriptionDetailDto result = prescriptionService.read(prescriptionKey);

        // Then
        assertNotNull(result);
        assertEquals(prescriptionDetailDto.getNumeroConsultation(), result.getNumeroConsultation());
        assertEquals(prescriptionDetailDto.getMedicamentCode(), result.getMedicamentCode());
        assertEquals(prescriptionDetailDto.getNombrePrises(), result.getNombrePrises());
        
        verify(prescriptionRepository).findById(prescriptionKey);
        verify(prescriptionMapper).toDto(prescription);
    }

    @Test
    @DisplayName("Doit lever NotFoundException quand la prescription n'existe pas")
    void testReadNotFound() {
        // Given
        PrescriptionKey invalidKey = new PrescriptionKey();
        invalidKey.setConsultationNumero(999);
        invalidKey.setMedicamentCode("INEXISTANT");
        
        when(prescriptionRepository.findById(invalidKey)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundException.class, () -> prescriptionService.read(invalidKey));
        
        verify(prescriptionRepository).findById(invalidKey);
        verify(prescriptionMapper, never()).toDto(any());
    }

    @Test
    @DisplayName("Doit créer une nouvelle prescription")
    void testAdd() {
        // Given
        when(prescriptionMapper.toEntity(prescriptionDetailDto)).thenReturn(prescription);
        when(prescriptionRepository.save(prescription)).thenReturn(prescription);
        when(prescriptionMapper.toDto(prescription)).thenReturn(prescriptionDetailDto);

        // When
        PrescriptionDetailDto result = prescriptionService.add(prescriptionDetailDto);

        // Then
        assertNotNull(result);
        assertEquals(prescriptionDetailDto.getNumeroConsultation(), result.getNumeroConsultation());
        assertEquals(prescriptionDetailDto.getMedicamentCode(), result.getMedicamentCode());
        
        verify(prescriptionMapper).toEntity(prescriptionDetailDto);
        verify(prescriptionRepository).save(prescription);
        verify(prescriptionMapper).toDto(prescription);
    }

    @Test
    @DisplayName("Doit mettre à jour une prescription existante")
    void testEdit() {
        // Given
        PrescriptionDetailDto updatedDto = new PrescriptionDetailDto();
        updatedDto.setNumeroConsultation(1);
        updatedDto.setMedicamentCode("PARA500");
        updatedDto.setMedicamentLibelle("Paracétamol 500mg");
        updatedDto.setNombrePrises(4); // Changement du nombre de prises

        when(prescriptionRepository.findById(prescriptionKey)).thenReturn(Optional.of(prescription));
        when(prescriptionMapper.updateEntity(updatedDto, prescription)).thenReturn(prescription);
        when(prescriptionRepository.save(prescription)).thenReturn(prescription);
        when(prescriptionMapper.toDto(prescription)).thenReturn(updatedDto);

        // When
        PrescriptionDetailDto result = prescriptionService.edit(prescriptionKey, updatedDto);

        // Then
        assertNotNull(result);
        assertEquals(updatedDto.getNombrePrises(), result.getNombrePrises());
        
        verify(prescriptionRepository).findById(prescriptionKey);
        verify(prescriptionMapper).updateEntity(updatedDto, prescription);
        verify(prescriptionRepository).save(prescription);
        verify(prescriptionMapper).toDto(prescription);
    }

    @Test
    @DisplayName("Doit supprimer une prescription")
    void testDelete() {
        // Given
        // When
        prescriptionService.delete(prescriptionKey);

        // Then
        verify(prescriptionRepository).deleteById(prescriptionKey);
    }

    @Test
    @DisplayName("Doit récupérer les prescriptions d'une consultation avec pagination")
    void testFindPrescriptionsByConsultationNumero() {
        // Given
        int consultationNumero = 1;
        Page<Prescription> prescriptionPage = new PageImpl<>(List.of(prescription));
        
        when(prescriptionRepository.findByConsultationNumero(consultationNumero, pageable))
                .thenReturn(prescriptionPage);
        when(prescriptionMapper.toDto(prescription)).thenReturn(prescriptionDetailDto);

        // When
        PagedModel<PrescriptionDetailDto> result = prescriptionService
                .findPrescriptionsByConsultationNumero(consultationNumero, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        
        verify(prescriptionRepository).findByConsultationNumero(consultationNumero, pageable);
    }

    @Test
    @DisplayName("Doit retourner une page vide quand aucune prescription n'existe pour la consultation")
    void testFindPrescriptionsByConsultationNumero_EmptyResult() {
        // Given
        int consultationNumero = 999;
        Page<Prescription> emptyPage = new PageImpl<>(List.of());
        
        when(prescriptionRepository.findByConsultationNumero(consultationNumero, pageable))
                .thenReturn(emptyPage);

        // When
        PagedModel<PrescriptionDetailDto> result = prescriptionService
                .findPrescriptionsByConsultationNumero(consultationNumero, pageable);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        
        verify(prescriptionRepository).findByConsultationNumero(consultationNumero, pageable);
    }

    @Test
    @DisplayName("Doit remplacer toutes les prescriptions d'une consultation")
    void testReplaceAllByConsultationNumero() {
        // Given
        int consultationNumero = 1;
        
        // Nouvelles prescriptions
        PrescriptionDetailDto newPrescription1 = new PrescriptionDetailDto();
        newPrescription1.setNumeroConsultation(1);
        newPrescription1.setMedicamentCode("IBUP400");
        newPrescription1.setNombrePrises(2);
        
        PrescriptionDetailDto newPrescription2 = new PrescriptionDetailDto();
        newPrescription2.setNumeroConsultation(1);
        newPrescription2.setMedicamentCode("DOLIP1000");
        newPrescription2.setNombrePrises(3);
        
        List<PrescriptionDetailDto> newPrescriptionsDto = List.of(newPrescription1, newPrescription2);
        
        // Entités correspondantes
        Prescription entity1 = new Prescription();
        Prescription entity2 = new Prescription();
        List<Prescription> newEntities = List.of(entity1, entity2);
        
        // Anciennes prescriptions à supprimer
        List<Prescription> oldPrescriptions = List.of(prescription);
        
        when(prescriptionMapper.toEntity(newPrescription1)).thenReturn(entity1);
        when(prescriptionMapper.toEntity(newPrescription2)).thenReturn(entity2);
        when(prescriptionRepository.findByConsultationNumero(consultationNumero)).thenReturn(oldPrescriptions);
        when(prescriptionRepository.saveAll(newEntities)).thenReturn(newEntities);
        when(prescriptionMapper.toDto(entity1)).thenReturn(newPrescription1);
        when(prescriptionMapper.toDto(entity2)).thenReturn(newPrescription2);

        // When
        List<PrescriptionDetailDto> result = prescriptionService
                .replaceAllByConsultationNumero(consultationNumero, newPrescriptionsDto);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(newPrescription1));
        assertTrue(result.contains(newPrescription2));
        
        verify(prescriptionRepository).findByConsultationNumero(consultationNumero);
        verify(prescriptionRepository).deleteAll(oldPrescriptions);
        verify(prescriptionRepository).saveAll(newEntities);
        verify(prescriptionMapper, times(2)).toEntity(any());
        verify(prescriptionMapper, times(2)).toDto(any());
    }

    @Test
    @DisplayName("Doit remplacer par une liste vide (suppression de toutes les prescriptions)")
    void testReplaceAllByConsultationNumero_EmptyList() {
        // Given
        int consultationNumero = 1;
        List<PrescriptionDetailDto> emptyList = List.of();
        List<Prescription> oldPrescriptions = List.of(prescription);
        
        when(prescriptionRepository.findByConsultationNumero(consultationNumero)).thenReturn(oldPrescriptions);
        when(prescriptionRepository.saveAll(List.of())).thenReturn(List.of());

        // When
        List<PrescriptionDetailDto> result = prescriptionService
                .replaceAllByConsultationNumero(consultationNumero, emptyList);

        // Then
        assertNotNull(result);
        assertEquals(0, result.size());
        
        verify(prescriptionRepository).findByConsultationNumero(consultationNumero);
        verify(prescriptionRepository).deleteAll(oldPrescriptions);
        verify(prescriptionRepository).saveAll(List.of());
    }

    @Test
    @DisplayName("Doit gérer le cas où il n'y a pas d'anciennes prescriptions à supprimer")
    void testReplaceAllByConsultationNumero_NoOldPrescriptions() {
        // Given
        int consultationNumero = 2;
        PrescriptionDetailDto newPrescription = new PrescriptionDetailDto();
        newPrescription.setNumeroConsultation(2);
        newPrescription.setMedicamentCode("AMOX1G");
        newPrescription.setNombrePrises(3);
        
        List<PrescriptionDetailDto> newPrescriptionsDto = List.of(newPrescription);
        Prescription newEntity = new Prescription();
        List<Prescription> newEntities = List.of(newEntity);
        
        when(prescriptionRepository.findByConsultationNumero(consultationNumero)).thenReturn(List.of());
        when(prescriptionMapper.toEntity(newPrescription)).thenReturn(newEntity);
        when(prescriptionRepository.saveAll(newEntities)).thenReturn(newEntities);
        when(prescriptionMapper.toDto(newEntity)).thenReturn(newPrescription);

        // When
        List<PrescriptionDetailDto> result = prescriptionService
                .replaceAllByConsultationNumero(consultationNumero, newPrescriptionsDto);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(newPrescription, result.get(0));
        
        verify(prescriptionRepository).findByConsultationNumero(consultationNumero);
        verify(prescriptionRepository).deleteAll(List.of());
        verify(prescriptionRepository).saveAll(newEntities);
    }
}