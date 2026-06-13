package com.lexecuador.soap;
import com.lexecuador.entity.*;import com.lexecuador.repository.*;import com.lexecuador.service.UsuarioService;
import org.springframework.ws.server.endpoint.annotation.*;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.time.LocalDate;
@Endpoint public class LexSoapEndpoint{ private static final String NS="http://lexecuador.com/soap"; 
private final UsuarioService usuarioService; 
private final ActuacionRepository actuacionRepo; 
private final ProcesoRepository procesoRepo; 
public LexSoapEndpoint(UsuarioService usuarioService,ActuacionRepository actuacionRepo,ProcesoRepository procesoRepo){this.usuarioService=usuarioService;this.actuacionRepo=actuacionRepo;this.procesoRepo=procesoRepo;} private String txt(Element e,String tag){return e.getElementsByTagNameNS(NS,tag).item(0).getTextContent();} private Element response(String root,String... data){ try{Document d=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument(); Element r=d.createElementNS(NS,"tns:"+root); d.appendChild(r); for(int i=0;i<data.length;i+=2){Element n=d.createElementNS(NS,"tns:"+data[i]); n.setTextContent(data[i+1]); r.appendChild(n);} return r;}catch(Exception ex){throw new RuntimeException(ex);} }
 @PayloadRoot(namespace=NS,localPart="loginAbogadoRequest") @ResponsePayload public Element loginAbogado(@RequestPayload Element req){ Usuario u=usuarioService.loginSoapAbogado(txt(req,"username"),txt(req,"password")); return response("loginAbogadoResponse","mensaje","ABOGADO autenticado por SOAP/JAAS","abogadoId",String.valueOf(u.getReferenciaId())); }
 @PayloadRoot(namespace=NS,localPart="registrarActuacionRequest") @ResponsePayload public Element registrar(@RequestPayload Element req){ Usuario u=usuarioService.loginSoapAbogado(txt(req,"username"),txt(req,"password")); Proceso p=procesoRepo.findById(Long.valueOf(txt(req,"procesoId"))).orElseThrow(); if(!p.getAbogado().getId().equals(u.getReferenciaId())) throw new RuntimeException("El abogado no pertenece a este proceso"); Actuacion a=new Actuacion(); a.setProceso(p); a.setFecha(LocalDate.parse(txt(req,"fecha"))); a.setDescripcion(txt(req,"descripcion")); a.setProximaFecha(LocalDate.parse(txt(req,"proximaFecha"))); a.setTipoActuacion(txt(req,"tipoActuacion")); actuacionRepo.save(a); return response("registrarActuacionResponse","mensaje","Actuación registrada correctamente","actuacionId",String.valueOf(a.getId())); } }
  