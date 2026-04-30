const runtimeEnv = (window as unknown as { __SMARTSHIP_ENV__?: { apiUrl?: string } }).__SMARTSHIP_ENV__;

export const environment = {
  production: false,
  apiUrl: runtimeEnv?.apiUrl ?? 'http://localhost:8080/api'
};
