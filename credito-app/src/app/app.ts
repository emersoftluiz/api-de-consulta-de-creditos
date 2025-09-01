import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpClientModule } from '@angular/common/http';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { catchError, finalize } from 'rxjs/operators';
import { throwError } from 'rxjs';

// Interface para tipar a resposta da API
interface Credito {
  numeroCredito: string;
  numeroNfse: string;
  dataConstituicao: string;
  valorIssqn: number;
  tipoCredito: string;
  simplesNacional: boolean;
  aliquota: number;
  valorFaturado: number;
  valorDeducao: number;
  baseCalculo: number;
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, HttpClientModule, FormsModule, CurrencyPipe, DatePipe],
  template: `
    <!-- Container principal -->
    <div class="main-container">
      <div class="card-container">
        <!-- Título e subtítulo da aplicação -->
        <header>
          <h1>Consulta de Créditos</h1>
          <p class="subtitle">Busque por número de NFS-e ou número de crédito.</p>
        </header>

        <!-- Formulário de busca -->
        <div class="search-form">
          <input
            [(ngModel)]="searchQuery"
            type="text"
            placeholder="Digite o número..."
          >
          <button
            (click)="searchByNfse()"
            [disabled]="!searchQuery()"
            class="button-nfse"
          >
            Buscar por NFS-e
          </button>
          <button
            (click)="searchByCredito()"
            [disabled]="!searchQuery()"
            class="button-credito"
          >
            Buscar por Crédito
          </button>
        </div>

        <!-- Indicador de carregamento -->
        @if (loading()) {
          <div class="loading-indicator">
            <div class="spinner"></div>
            <span>Buscando...</span>
          </div>
        }

        <!-- Exibição de mensagens de erro ou sucesso -->
        @if (message()) {
          <div class="message-box error">
            <p><strong>Erro:</strong> {{ message() }}</p>
          </div>
        }

        <!-- Tabela de resultados -->
        @if (creditos().length > 0) {
          <div class="table-container">
            <table>
              <thead>
                <tr>
                  <th>Número do Crédito</th>
                  <th>Número da NFS-e</th>
                  <th>Data</th>
                  <th>Valor ISSQN</th>
                  <th>Tipo</th>
                  <th>SN</th>
                </tr>
              </thead>
              <tbody>
                @for (credito of creditos(); track credito.numeroCredito) {
                  <tr>
                    <td>{{ credito.numeroCredito }}</td>
                    <td>{{ credito.numeroNfse }}</td>
                    <td>{{ credito.dataConstituicao | date:'dd/MM/yyyy' }}</td>
                    <td>{{ credito.valorIssqn | currency:'BRL':'symbol':'1.2-2' }}</td>
                    <td>{{ credito.tipoCredito }}</td>
                    <td>{{ credito.simplesNacional ? 'Sim' : 'Não' }}</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
      </div>
    </div>
  `,
  styles: [`
    :host {
      display: block;
      height: 100%;
      font-family: Arial, sans-serif;
    }
    
    .main-container {
      min-height: 100vh;
      background-color: #e2e8f0; /* similar ao slate-100 */
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 1rem;
    }
    
    .card-container {
      width: 100%;
      max-width: 1280px;
      background-color: #fff;
      padding: 2rem;
      border-radius: 1rem; /* rounded-xl */
      box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06); /* shadow-2xl */
      border: 1px solid #e5e7eb; /* border-gray-200 */
    }
    
    header {
      text-align: center;
      margin-bottom: 2rem;
    }
    
    h1 {
      font-size: 2.25rem; /* text-3xl md:text-4xl */
      font-weight: 800; /* font-extrabold */
      color: #1e40af; /* text-blue-700 */
    }
    
    .subtitle {
      margin-top: 0.5rem;
      font-size: 1rem; /* text-md */
      color: #4b5563; /* text-gray-600 */
    }
    
    .search-form {
      display: flex;
      flex-direction: column;
      gap: 1rem;
      margin-bottom: 1.5rem;
    }
    
    input {
      width: 100%;
      padding: 0.75rem;
      font-size: 0.875rem; /* text-sm */
      color: #1f2937; /* text-gray-800 */
      border: 2px solid #d1d5db; /* border-gray-300 */
      border-radius: 0.5rem; /* rounded-lg */
      outline: none;
    }
    
    input:focus {
      border-color: #3b82f6; /* focus:ring-blue-500 */
      box-shadow: 0 0 0 2px #bfdbfe; /* focus:ring-2 */
    }

    button {
      width: 100%;
      padding: 0.75rem 1.5rem;
      font-weight: bold;
      border-radius: 0.5rem; /* rounded-lg */
      box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
      transition: background-color 0.2s ease-in-out;
    }
    
    .button-nfse {
      background-color: #2563eb; /* bg-blue-600 */
      color: #fff;
    }

    .button-nfse:hover {
      background-color: #1d4ed8; /* hover:bg-blue-700 */
    }

    .button-credito {
      background-color: #4f46e5; /* bg-indigo-600 */
      color: #fff;
    }
    
    .button-credito:hover {
      background-color: #4338ca; /* hover:bg-indigo-700 */
    }

    button:disabled {
      background-color: #93c5fd; /* disabled:bg-blue-300 */
      cursor: not-allowed;
    }

    .loading-indicator {
      display: flex;
      justify-content: center;
      align-items: center;
      padding: 2rem;
      gap: 0.75rem;
    }

    .spinner {
      width: 2rem;
      height: 2rem;
      border: 4px solid #3b82f6;
      border-top-color: transparent;
      border-radius: 50%;
      animation: spin 1s linear infinite;
    }

    @keyframes spin {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }

    .message-box {
      padding: 1rem;
      border-radius: 0.5rem;
      position: relative;
      margin-bottom: 1rem;
    }
    
    .error {
      background-color: #fee2e2; /* bg-red-100 */
      border: 1px solid #f87171; /* border-red-400 */
      color: #b91c1c; /* text-red-700 */
    }

    .table-container {
      overflow-x-auto;
      border-radius: 0.5rem;
      box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
      border: 1px solid #e5e7eb;
    }

    table {
      min-width: 100%;
      border-collapse: collapse;
    }

    thead {
      background-color: #f9fafb; /* bg-gray-50 */
    }

    th, td {
      padding: 0.75rem 1.5rem;
      text-align: left;
      font-size: 0.875rem; /* text-sm */
      border-bottom: 1px solid #e5e7eb; /* divide-gray-200 */
    }

    th {
      font-weight: bold;
      color: #6b7280; /* text-gray-500 */
      text-transform: uppercase;
    }

    td {
      color: #6b7280; /* text-gray-500 */
    }

    tbody tr:hover {
      background-color: #f3f4f6; /* hover:bg-gray-100 */
    }

    /* Responsividade */
    @media (min-width: 768px) {
      .search-form {
        flex-direction: row;
        gap: 1rem;
      }
    }
  `],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class App {
  // Use `inject` para obter serviços, é a prática recomendada em componentes standalone
  private http = inject(HttpClient);

  // URL base da sua API
  // CORRIGIDO: A URL agora é relativa para usar o proxy do Angular
  private apiUrl = '/api/creditos';

  // Sinais para gerenciar o estado da aplicação de forma reativa
  searchQuery = signal('');
  creditos = signal<Credito[]>([]);
  loading = signal(false);
  message = signal('');

  // Método de busca para o endpoint /api/creditos/{numeroNfse}
  searchByNfse(): void {
    if (!this.searchQuery()) {
      this.message.set('Por favor, digite um número de NFS-e para buscar.');
      this.creditos.set([]);
      return;
    }

    this.message.set('');
    this.loading.set(true);

    this.http.get<Credito[]>(`${this.apiUrl}/${this.searchQuery()}`)
      .pipe(
        catchError(this.handleError),
        finalize(() => this.loading.set(false))
      )
      .subscribe(data => {
        if (data && data.length > 0) {
          this.creditos.set(data);
        } else {
          this.creditos.set([]);
          this.message.set('Nenhum crédito encontrado para a NFS-e fornecida.');
        }
      });
  }

  // Método de busca para o endpoint /api/creditos/credito/{numeroCredito}
  searchByCredito(): void {
    if (!this.searchQuery()) {
      this.message.set('Por favor, digite um número de crédito para buscar.');
      this.creditos.set([]);
      return;
    }

    this.message.set('');
    this.loading.set(true);

    this.http.get<Credito>(`${this.apiUrl}/credito/${this.searchQuery()}`)
      .pipe(
        catchError(this.handleError),
        finalize(() => this.loading.set(false))
      )
      .subscribe(data => {
        if (data) {
          // A API retorna um único objeto, então o encapsulamos em um array
          this.creditos.set([data]);
        } else {
          this.creditos.set([]);
          this.message.set('Nenhum crédito encontrado com o número fornecido.');
        }
      });
  }

  // Método privado para tratamento de erros de API
  private handleError = (error: HttpErrorResponse) => {
    console.error('API Error:', error);
    this.creditos.set([]);
    if (error.status === 404) {
      this.message.set('Recurso não encontrado. Verifique se o número está correto.');
    } else if (error.status === 0) {
      // A mensagem de erro de conexão é mantida, mas agora é mais provável que indique
      // um problema real com o backend ou a URL relativa.
      this.message.set('Erro de conexão. Verifique se a sua API de backend está rodando e acessível.');
    } else {
      this.message.set('Ocorreu um erro inesperado. Por favor, tente novamente.');
    }
    return throwError(() => new Error('Something bad happened; please try again later.'));
  };
}