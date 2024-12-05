//package werkzeug;
//
//import entity.Route;
//import repository.RoutingTableRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//import java.net.InetAddress;
//import java.util.List;
//import java.util.Map;
//
// FOR RESTful SCHNITTSTELLE
//
//@RestController
//@RequestMapping("/api/routing")
//public class RoutingTableHandler implements IRoutingTableHandler {
//
//    private final RoutingTableRepository routingTableRepository;
//
//    @Autowired
//    public RoutingTableHandler(RoutingTableRepository routingTableRepository) {
//        this.routingTableRepository = routingTableRepository;
//    }
//
//    /**
//     * @param otherRoutes
//     * @param srcGateway
//     */
//    @Override
//    @PostMapping("/update")
//    public void updateRoutingTable(@RequestBody Map<InetAddress, List<Route>> otherRoutes, @RequestParam InetAddress srcGateway) {
//
//    }
//
//    /**
//     * @return
//     */
//    @Override
//    @GetMapping
//    public List<Route> getAllRoutes() {
//        return List.of();
//    }
//}
//
