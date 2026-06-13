import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { ProcesoService } from '../services/proceso.service';

@Component({
  selector: 'app-procesos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './procesos.component.html'
})
export class ProcesosComponent implements OnInit {
  procesos: any[] = [];
  actuaciones: any[] = [];
  seleccionado: any = null;
  cargando = false;
  mensaje = '';
  error = '';

  claveSoap = '123456';

  nueva = {
    fecha: this.hoy(),
    tipoActuacion: 'AUDIENCIA',
    descripcion: '',
    proximaFecha: this.hoy()
  };

  constructor(
    public auth: AuthService,
    private service: ProcesoService,
    private router: Router
  ) {}

  ngOnInit() {
    this.cargarProcesos();
  }

  cargarProcesos() {
    const id = this.auth.referenciaId();
    const rol = this.auth.rol();
    this.cargando = true;
    this.error = '';

    const peticion = rol === 'ABOGADO'
      ? this.service.procesosAbogado(id)
      : this.service.procesosCliente(id);

    peticion.subscribe({
      next: r => {
        this.procesos = r;
        this.cargando = false;
      },
      error: () => {
        this.error = 'No se pudieron cargar los procesos.';
        this.cargando = false;
      }
    });
  }

  ver(p: any) {
    this.seleccionado = p;
    this.mensaje = '';
    this.error = '';
    this.service.actuaciones(p.id).subscribe({
      next: r => this.actuaciones = r,
      error: () => this.error = 'No se pudieron cargar las actuaciones.'
    });
  }

  registrarActuacionSoap() {
    if (!this.seleccionado) {
      this.error = 'Selecciona un proceso primero.';
      return;
    }

    if (!this.nueva.descripcion.trim()) {
      this.error = 'Escribe la descripción de la actuación.';
      return;
    }

    const username = localStorage.getItem('username') || 'abogado1';
    const xml = `
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://lexecuador.com/soap">
  <soapenv:Header/>
  <soapenv:Body>
    <soap:registrarActuacionRequest>
      <soap:username>${this.escapeXml(username)}</soap:username>
      <soap:password>${this.escapeXml(this.claveSoap)}</soap:password>
      <soap:procesoId>${this.seleccionado.id}</soap:procesoId>
      <soap:fecha>${this.escapeXml(this.nueva.fecha)}</soap:fecha>
      <soap:descripcion>${this.escapeXml(this.nueva.descripcion)}</soap:descripcion>
      <soap:proximaFecha>${this.escapeXml(this.nueva.proximaFecha)}</soap:proximaFecha>
      <soap:tipoActuacion>${this.escapeXml(this.nueva.tipoActuacion)}</soap:tipoActuacion>
    </soap:registrarActuacionRequest>
  </soapenv:Body>
</soapenv:Envelope>`;

    this.cargando = true;
    this.mensaje = '';
    this.error = '';

    fetch('http://localhost:8081/ws', {
      method: 'POST',
      headers: { 'Content-Type': 'text/xml; charset=utf-8' },
      body: xml
    })
      .then(async response => {
        const texto = await response.text();
        if (!response.ok || texto.includes('Fault')) {
          throw new Error(texto);
        }
        this.mensaje = 'Actuación registrada correctamente mediante SOAP.';
        this.nueva.descripcion = '';
        this.ver(this.seleccionado);
      })
      .catch(() => {
        this.error = 'No se pudo registrar la actuación por SOAP. Revisa usuario, clave y proceso asignado.';
      })
      .finally(() => this.cargando = false);
  }

  salir() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }

  private hoy(): string {
    return new Date().toISOString().slice(0, 10);
  }

  private escapeXml(valor: string): string {
    return valor
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&apos;');
  }
}
