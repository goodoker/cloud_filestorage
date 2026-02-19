package ru.nelology.diplom.cloud_filestorage.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.nelology.diplom.cloud_filestorage.model.RevokedToken;
import ru.nelology.diplom.cloud_filestorage.repository.RevokedTokenRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
public class RevokenTokenServiceImpl implements RevokenTokenService{

    private static final Logger logger = LoggerFactory.getLogger(RevokenTokenServiceImpl.class);
    private final RevokedTokenRepository rtRepository;
    private Set<String> revokedTokenSet = new HashSet<>();

    public RevokenTokenServiceImpl(RevokedTokenRepository rtRepository) {
        this.rtRepository = rtRepository;
        List<RevokedToken> revokedTokenList = rtRepository.findAll();
        if (revokedTokenList.size() > 0) {
            this.revokedTokenSet = revokedTokenList.stream().map(RevokedToken::getToken).collect(Collectors.toSet());
            logger.info("Revoked tokens loaded from database");
        } else {
            logger.info("Revoked tokens set is empty");
        }
    }
    @Override
    public boolean isTokenRevoked(String token){
        if (revokedTokenSet.contains(token)) return true;
        return false;
    }
    @Override
    public void saveRevokedToken(String token){
        if (isTokenRevoked(token)) {
            logger.info("Token {} already was revoked", token);
            return;
        }
        revokedTokenSet.add(token);
        RevokedToken rvToken = new RevokedToken(token);
        rtRepository.save(rvToken);
        logger.info("Token {} was revoked", token);
    }
}
