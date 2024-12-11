//package repository;
//import entity.User;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.net.InetAddress;
//import java.util.List;
//
///**
// * UserRepository, Database for material.User
// * Entities: material.User (Route)
// * Primary Key: id (Long)
// **/
//@Repository
//public interface UserRepository extends JpaRepository<User, Long> {
//    /**
//     * Gibt alle Routen zu einer bestimmten Zieladresse zurück.
//     */
//    @Transactional(readOnly = true)
//    //@Lock(LockModeType.PESSIMISTIC_WRITE)
//    List<User> findByAddress(InetAddress address);
//
//    /**
//     * Gibt alle Routen zu einem bestimmten Gateway zurück.
//     */
//    @Transactional(readOnly = true)
//    //@Lock(LockModeType.PESSIMISTIC_WRITE)
//    List<User> findByName(String name);
//
//    @Modifying
//    @Transactional
//    @Query("DELETE FROM User u WHERE u.name = :name")
//        //@Lock(LockModeType.PESSIMISTIC_WRITE)
//    void deleteByName(@Param("name") String name);
//
//    @Modifying
//    @Transactional
//    @Query("DELETE FROM User u WHERE u.address = :address")
//        //@Lock(LockModeType.PESSIMISTIC_WRITE)
//    void deleteByAddress(@Param("address") InetAddress address);
//}
