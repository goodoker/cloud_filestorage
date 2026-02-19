package ru.nelology.diplom.cloud_filestorage.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import ru.nelology.diplom.cloud_filestorage.model.RevokedToken;
import ru.nelology.diplom.cloud_filestorage.repository.RevokedTokenRepository;

public class RevokenTokenServiceImplTest {
    @Mock
    RevokedTokenRepository rtRepository;

    @InjectMocks
    RevokenTokenServiceImpl rtService;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void saveRevokedTokenTest(){
        //arrange
        String token = "Revoked token";
        RevokedToken rt = new RevokedToken(token);
        //act
        rtService.saveRevokedToken(token);
        //assert
        Mockito.verify(rtRepository).save(rt);
    }
    @Test
    public void isTokenRevokedTest(){
        //arrange
        String token = "Revoked token";
        String token2 = "bla-bla-bla";
        RevokedToken rt = new RevokedToken(token);
        rtService.saveRevokedToken(token);

        //act
        boolean res = rtService.isTokenRevoked(token);
        boolean res2 = rtService.isTokenRevoked(token2);

        //assert
        Assertions.assertTrue(res);
        Assertions.assertFalse(res2);
    }
}
