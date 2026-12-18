package ru.vrtourney.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import ru.vrtourney.repository.ImportCandidateRepository;
import ru.vrtourney.service.ImportService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
@Controller @RequestMapping("/moderation")
public class ModerationController {
 private final ImportService importer;private final ImportCandidateRepository candidates;private final String secret;
 public ModerationController(ImportService importer,ImportCandidateRepository candidates,@Value("${MODERATOR_KEY:}") String secret){this.importer=importer;this.candidates=candidates;this.secret=secret;}
 private boolean authorized(String key){return secret.length()>=16 && MessageDigest.isEqual(secret.getBytes(StandardCharsets.UTF_8),key.getBytes(StandardCharsets.UTF_8));}
 @GetMapping public String form(){return "moderation";}
 @PostMapping public String action(@RequestParam(defaultValue="") String key,@RequestParam(defaultValue="list") String action,@RequestParam(defaultValue="0") long id,Model model){
  if(!authorized(key)){model.addAttribute("message","Доступ закрыт. Введите ключ редактора.");return "moderation";}
  try {
   if("import".equals(action))model.addAttribute("message","Добавлено в очередь: "+importer.fetch());
   if("approve".equals(action)||"reject".equals(action)){importer.review(id,"approve".equals(action));model.addAttribute("message","Решение сохранено.");}
  } catch(Exception e){model.addAttribute("message","Не удалось выполнить операцию. Проверьте доступность RSS и повторите позже.");}
  model.addAttribute("authorized",true);model.addAttribute("candidates",candidates.findTop50ByStatusOrderByIdDesc("PENDING"));return "moderation";
 }
}
