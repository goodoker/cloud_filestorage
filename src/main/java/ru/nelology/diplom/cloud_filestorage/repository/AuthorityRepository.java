package ru.nelology.diplom.cloud_filestorage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.nelology.diplom.cloud_filestorage.model.Authority;

@Repository
public interface AuthorityRepository extends JpaRepository<Authority, Long> {
}
