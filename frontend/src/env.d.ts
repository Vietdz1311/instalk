/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, unknown>
  export default component
}

interface ImportMetaEnv {
  readonly VITE_GOOGLE_CLIENT_ID: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

declare namespace google.accounts.oauth2 {
  interface TokenClientConfig {
    client_id: string
    scope: string
    callback: (response: TokenResponse) => void
    error_callback?: (error: { type?: string; message?: string }) => void
  }

  interface TokenResponse {
    access_token?: string
    error?: string
    error_description?: string
  }

  interface TokenClient {
    requestAccessToken: (overrideConfig?: { prompt?: string }) => void
  }

  function initTokenClient(config: TokenClientConfig): TokenClient
}

declare namespace google.accounts.id {
  interface CredentialResponse {
    credential: string
    select_by?: string
  }

  interface IdConfiguration {
    client_id: string
    callback: (response: CredentialResponse) => void
    auto_select?: boolean
    cancel_on_tap_outside?: boolean
  }

  function initialize(config: IdConfiguration): void
}

interface Window {
  google?: {
    accounts: {
      id: typeof google.accounts.id
      oauth2: typeof google.accounts.oauth2
    }
  }
}

declare global {
  interface HTMLElement {
    _clickOutsideHandler?: (event: MouseEvent) => void
  }
}
