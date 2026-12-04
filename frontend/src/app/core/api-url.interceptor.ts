import { HttpInterceptorFn } from '@angular/common/http';
import { environment } from '../../environments/environment';

// Antepone environment.apiUrl a las rutas relativas (/api/...), sin duplicar barras.
// Con apiUrl vacío (desarrollo) la petición queda igual y la atiende proxy.conf.json.
export const apiUrlInterceptor: HttpInterceptorFn = (req, next) => {
  const base = (environment.apiUrl ?? '').trim().replace(/\/+$/, '');

  if (!base || /^[a-z][a-z\d+.-]*:\/\//i.test(req.url)) {
    return next(req);
  }

  const ruta = req.url.startsWith('/') ? req.url : '/' + req.url;
  return next(req.clone({ url: base + ruta }));
};
