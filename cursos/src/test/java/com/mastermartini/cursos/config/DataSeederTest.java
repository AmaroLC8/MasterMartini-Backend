package com.mastermartini.cursos.config;

import com.mastermartini.cursos.model.Curso;
import com.mastermartini.cursos.repository.CursoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private CursoRepository cursoRepository;

    @Test
    @SuppressWarnings("unchecked")
    void enBaseVaciaSiembraSeisCursosConVideosCloudinary() {
        when(cursoRepository.count()).thenReturn(0L);
        DataSeeder seeder = new DataSeeder(cursoRepository);

        seeder.run();

        ArgumentCaptor<List<Curso>> captor = ArgumentCaptor.forClass(List.class);
        verify(cursoRepository).saveAll(captor.capture());

        List<Curso> sembrados = captor.getValue();
        assertEquals(6, sembrados.size());
        for (Curso curso : sembrados) {
            assertNotNull(curso.getVideoResumenUrl());
            assertFalse(curso.getVideoResumenUrl().isBlank());
            assertTrue(curso.getVideoResumenUrl().startsWith("https://res.cloudinary.com/"));
        }
        verify(cursoRepository, times(6)).asignarVideoResumenSiFaltaOAntiguo(anyString(), anyString(), anyList());
        verify(cursoRepository, atLeastOnce()).asignarVideoLeccionSiFaltaOAntiguo(anyString(), anyString(), anyList());
    }

    @Test
    void enBaseExistenteNoDuplicaCursosPeroCompletaVideosFaltantes() {
        when(cursoRepository.count()).thenReturn(6L);
        DataSeeder seeder = new DataSeeder(cursoRepository);

        seeder.run();

        verify(cursoRepository, never()).saveAll(anyList());
        verify(cursoRepository, times(6)).asignarVideoResumenSiFaltaOAntiguo(anyString(), anyString(), anyList());
        verify(cursoRepository, atLeastOnce()).asignarVideoLeccionSiFaltaOAntiguo(anyString(), anyString(), anyList());
    }
}
