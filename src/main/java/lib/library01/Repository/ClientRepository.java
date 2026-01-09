package lib.library01.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import lib.library01.Models.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

}
