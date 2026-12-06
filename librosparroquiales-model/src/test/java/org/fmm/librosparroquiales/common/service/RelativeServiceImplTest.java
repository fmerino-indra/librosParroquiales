package org.fmm.librosparroquiales.common.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.fmm.librosparroquiales.common.model.Relative;
import org.fmm.librosparroquiales.common.repository.RelativeRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class RelativeServiceImplTest {

    @Mock
    private RelativeRepository relativeRepository;

    @InjectMocks
    private RelativeServiceImpl service;

    @Test
    void saveRelativeDelegatesToRepositoryAndReturnsSavedRelative() {
        Relative relative = new Relative();
        Relative savedRelative = new Relative();
        when(relativeRepository.save(relative)).thenReturn(savedRelative);

        assertSame(savedRelative, service.saveRelative(relative));
        verify(relativeRepository).save(relative);
    }

    @Test
    void saveRelativeReturnsInputWhenRepositoryReturnsSameInstance() {
        Relative relative = new Relative();
        when(relativeRepository.save(relative)).thenReturn(relative);

        assertSame(relative, service.saveRelative(relative));
        verify(relativeRepository).save(relative);
    }

    @Test
    void saveRelativePropagatesRepositoryFailure() {
        Relative relative = new Relative();
        IllegalStateException failure = new IllegalStateException("save failed");
        when(relativeRepository.save(relative)).thenThrow(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.saveRelative(relative));

        assertSame(failure, thrown);
        verify(relativeRepository).save(relative);
    }
}
