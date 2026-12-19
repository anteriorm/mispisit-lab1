package ru.vrtourney.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vrtourney.model.ImportCandidate;
import ru.vrtourney.repository.ImportCandidateRepository;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.io.*;
import java.util.Set;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
@Service
public class ImportService {
 private static final URI FEED=URI.create("https://www.uploadvr.com/rss/");
 private static final Set<String> HOSTS=Set.of("www.uploadvr.com","uploadvr.com");
 private final ImportCandidateRepository candidates;
 private final NewsPublicationService publications;
 public ImportService(ImportCandidateRepository candidates,NewsPublicationService publications){this.candidates=candidates;this.publications=publications;}
 public static boolean allowedLink(String s){
  try{URI u=URI.create(s);return "https".equals(u.getScheme()) && HOSTS.contains(u.getHost()) && u.getUserInfo()==null && u.getPort()==-1 && u.getFragment()==null && s.length()<=600;}
  catch(Exception e){return false;}
 }
 @Transactional
 public synchronized int fetch() throws Exception {
  var client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).followRedirects(HttpClient.Redirect.NEVER).build();
  var response=client.send(HttpRequest.newBuilder(FEED).timeout(Duration.ofSeconds(12)).header("User-Agent","VR-Tourney-RSS/0.0.7").GET().build(),HttpResponse.BodyHandlers.ofInputStream());
  try(var stream=response.body()){
   if(response.statusCode()!=200)throw new IOException("RSS temporarily unavailable");
   var bytes=stream.readNBytes(2_000_001);
   if(bytes.length>2_000_000)throw new IOException("RSS too large");
   return parse(bytes);
  }
 }
 int parse(byte[] bytes) throws Exception {
  var factory=DocumentBuilderFactory.newInstance();
  factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
  factory.setFeature("http://xml.org/sax/features/external-general-entities",false);
  factory.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
  factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD,"");
  factory.setAttribute(javax.xml.XMLConstants.ACCESS_EXTERNAL_SCHEMA,"");
  factory.setXIncludeAware(false);factory.setExpandEntityReferences(false);
  var doc=factory.newDocumentBuilder().parse(new ByteArrayInputStream(bytes));
  var items=doc.getElementsByTagName("item");int added=0;
  for(int i=0;i<Math.min(items.getLength(),50);i++){
   Element item=(Element)items.item(i);String title=text(item,"title"),link=text(item,"link");
   if(title.isBlank()||title.length()>240||!ContentRules.tournament(title)||!ContentRules.safe(title)||!allowedLink(link)||candidates.existsByUrl(link))continue;
   candidates.save(new ImportCandidate(title,link));added++;
  }
  return added;
 }
 private static String text(Element e,String name){var nodes=e.getElementsByTagName(name);return nodes.getLength()==0?"":nodes.item(0).getTextContent().strip();}
 @Transactional public void review(long id, boolean approve){
  var c=candidates.lockById(id).orElseThrow();
  if(!"PENDING".equals(c.getStatus()))return;
  if(approve && allowedLink(c.getUrl()) && ContentRules.safe(c.getTitle()) && ContentRules.tournament(c.getTitle())){
   publications.publish(c.getTitle(),"Турниры","UploadVR","Внешний материал одобрен редактором. Источник: "+c.getUrl());
   c.setStatus("APPROVED");
  }else c.setStatus("REJECTED");
 }
}
