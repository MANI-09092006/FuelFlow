package com.fuelflow.controller;

import com.fuelflow.model.*;
import com.fuelflow.repo.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

@RestController @RequestMapping("/api")
public class MasterController {
 private final ProductRepository products; private final NozzleRepository nozzles; private final UserRepository users; private final org.springframework.jdbc.core.JdbcTemplate jdbc;
 public MasterController(ProductRepository p,NozzleRepository n,UserRepository u,org.springframework.jdbc.core.JdbcTemplate j){products=p;nozzles=n;users=u;jdbc=j;}
 private AppUser current(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 private Long managerId(AppUser u){return u.getRole()==Role.MANAGER?u.getId():u.getManagerId();}
 public record ProductView(Long id,String name,BigDecimal currentPrice,boolean active){}
 public record NozzleView(Long id,String code,ProductView product,BigDecimal currentMeter,boolean active){}
 private ProductView productView(Product p){return new ProductView(p.getId(),p.getName(),p.getCurrentPrice(),p.isActive());}
 private NozzleView nozzleView(Nozzle n){return new NozzleView(n.getId(),n.getCode(),productView(n.getProduct()),n.getCurrentMeter(),n.isActive());}
 @Transactional(readOnly=true) @GetMapping("/products") public List<ProductView> products(Principal p){Long manager=managerId(current(p));if(manager==null)return List.of();return products.findByManagerIdAndActiveTrue(manager).stream().map(this::productView).toList();}
 @Transactional(readOnly=true) @GetMapping("/nozzles") public List<NozzleView> nozzles(Principal p){Long manager=managerId(current(p));if(manager==null)return List.of();return nozzles.findByManagerIdAndActiveTrue(manager).stream().map(this::nozzleView).toList();}
 public record ProductRequest(String name,BigDecimal currentPrice){}
 @Transactional
 @PostMapping("/manager/products") public ProductView createProduct(@RequestBody ProductRequest r,Principal p){AppUser m=current(p);if(m.getRole()!=Role.MANAGER)throw new ResponseStatusException(HttpStatus.FORBIDDEN);if(r.name()==null||r.name().isBlank()||r.currentPrice()==null||r.currentPrice().signum()<0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter product name and a valid price");Product x=new Product();x.setName(r.name().trim());x.setCurrentPrice(r.currentPrice());x.setManagerId(m.getId());x=products.save(x);audit(m.getId(),"PRODUCT_CREATED","PRODUCT",x.getId(),java.util.Map.of("name",x.getName(),"price",x.getCurrentPrice()));return productView(x);}
 public record NozzleRequest(String code,Long productId,BigDecimal currentMeter){}
 @Transactional
 @PostMapping("/manager/nozzles") public NozzleView createNozzle(@RequestBody NozzleRequest r,Principal p){AppUser m=current(p);if(m.getRole()!=Role.MANAGER)throw new ResponseStatusException(HttpStatus.FORBIDDEN);Product product=products.findByIdAndManagerId(r.productId(),m.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select one of your station's products"));if(r.code()==null||r.code().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Nozzle code is required");Nozzle n=new Nozzle();n.setCode(r.code().trim());n.setProduct(product);n.setCurrentMeter(r.currentMeter()==null?BigDecimal.ZERO:r.currentMeter());n.setManagerId(m.getId());n=nozzles.save(n);audit(m.getId(),"NOZZLE_CREATED","NOZZLE",n.getId(),java.util.Map.of("code",n.getCode(),"product",product.getName()));return nozzleView(n);}
 @Transactional
 @PutMapping("/manager/products/{id}") public ProductView updateProduct(@PathVariable Long id,@RequestBody ProductRequest r,Principal p){AppUser m=current(p);Product x=products.findByIdAndManagerId(id,m.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(r.name()==null||r.name().isBlank()||r.currentPrice()==null||r.currentPrice().signum()<0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid product name and price");x.setName(r.name().trim());x.setCurrentPrice(r.currentPrice());x=products.save(x);audit(m.getId(),"PRODUCT_UPDATED","PRODUCT",x.getId(),java.util.Map.of("name",x.getName(),"price",x.getCurrentPrice()));return productView(x);}
 @Transactional
 @PutMapping("/manager/nozzles/{id}") public NozzleView updateNozzle(@PathVariable Long id,@RequestBody NozzleRequest r,Principal p){AppUser m=current(p);Nozzle n=nozzles.findByIdAndManagerId(id,m.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));Product product=products.findByIdAndManagerId(r.productId(),m.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Product does not belong to your station"));if(r.code()==null||r.code().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Nozzle code is required");n.setCode(r.code().trim());n.setProduct(product);if(r.currentMeter()!=null)n.setCurrentMeter(r.currentMeter());n=nozzles.save(n);audit(m.getId(),"NOZZLE_UPDATED","NOZZLE",n.getId(),java.util.Map.of("code",n.getCode(),"product",product.getName()));return nozzleView(n);}
 private void audit(Long managerId,String action,String type,Long id,java.util.Map<String,?> details){String json=new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(details).toString();jdbc.update("insert into audit_logs(actor_id,manager_id,action,entity_type,entity_id,details) values(?,?,?,?,?,?::jsonb)",managerId,managerId,action,type,id,json);}
}
