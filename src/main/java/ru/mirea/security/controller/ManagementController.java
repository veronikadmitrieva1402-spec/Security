package ru.mirea.security.controller;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import ru.mirea.security.domain.*;
import ru.mirea.security.repository.*;
import ru.mirea.security.service.AuditService;
@RestController
@RequestMapping("/api")
public class ManagementController {
 private final ServiceTypeRepository types;
 private final UserRepository users;
 private final AuditEventRepository audit;
 private final PasswordEncoder encoder;
 private final AuditService log;
 public ManagementController(ServiceTypeRepository types, UserRepository users, AuditEventRepository audit, PasswordEncoder encoder, AuditService log) {
  this.types=types;this.users=users;this.audit=audit;this.encoder=encoder;this.log=log;
 }
 record Reference(@NotBlank @Size(max=255) String name, boolean active) {}
 record Account(@NotBlank @Size(max=255) String username,@NotBlank @Size(max=255) String fullName,@NotEmpty Set<Role> roles,boolean active) {}
 record Password(@NotBlank String oldPassword,@NotBlank @Size(min=12,max=60) String newPassword) {}
 private Map<String,Object> view(UserAccount u){
  return Map.of("id",u.getId(),"username",u.getUsername(),"fullName",u.getFullName(),"roles",u.getRoles(),"active",u.isActive(),"mustChangePassword",u.isMustChangePassword());
 }
 private UserAccount user(UUID id){
  return users.findById(id).orElseThrow(()->new ru.mirea.security.error.NotFoundException("Пользователь не найден"));
 }
 @GetMapping("/references")
 public List<ServiceType> references(){
  return types.findAll();
 }
 @PostMapping("/references")
 public ServiceType create(@Valid @RequestBody Reference dto){
  return save(new ServiceType(),dto);
 }
 @PutMapping("/references/{id}")
 public ServiceType update(@PathVariable UUID id,@Valid @RequestBody Reference dto){
  return save(types.findById(id).orElseThrow(()->new ru.mirea.security.error.NotFoundException("Тип не найден")),dto);
 }
 private ServiceType save(ServiceType t,Reference d){
  t.setName(d.name());t.setActive(d.active());return types.save(t);
 }
 @GetMapping("/admin/users")
 public Page<Map<String,Object>> list(Pageable pageable){
  return users.findAll(pageable).map(this::view);
 }
 @PostMapping("/admin/users")
 public Map<String,Object> createUser(@Valid @RequestBody Account d){
  UserAccount u=new UserAccount(); apply(u,d);return reset(u);
 }
 @PutMapping("/admin/users/{id}")
 public Map<String,Object> updateUser(@PathVariable UUID id,@Valid @RequestBody Account d){
  UserAccount u=user(id);apply(u,d);return view(users.save(u));
 }
 private void apply(UserAccount u,Account d){
  u.setUsername(d.username());u.setFullName(d.fullName());u.setRoles(d.roles());u.setActive(d.active());
 }
 private Map<String,Object> reset(UserAccount u){
  String password="Aa1!"+UUID.randomUUID();u.setPassword(encoder.encode(password));u.setMustChangePassword(true);users.save(u);return Map.of("user",view(u),"temporaryPassword",password);
 }
 @PostMapping("/admin/users/{id}/reset-password")
 public Map<String,Object> reset(@PathVariable UUID id){
  return reset(user(id));
 }
 @GetMapping("/admin/audit")
 public Page<AuditEvent> audit(Pageable pageable){return audit.findAll(pageable);
 }
 @GetMapping("/auth/me")
 public Map<String,Object> me(Authentication a){return view(users.findByUsername(a.getName()).orElseThrow());
 }
 @PostMapping("/auth/change-password")
 public void password(Authentication a,@Valid @RequestBody Password d){
  UserAccount u=users.findByUsername(a.getName()).orElseThrow();
  if(!encoder.matches(d.oldPassword(),u.getPassword()))
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Неверный пароль");
  u.setPassword(encoder.encode(d.newPassword()));
  u.setMustChangePassword(false);users.save(u);
 }
}
