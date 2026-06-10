package com.tale;

import com.blade.Blade;
import com.blade.security.web.csrf.CsrfMiddleware;
import com.blade.validator.ValidatorMiddleware;
import com.tale.init.TaleLoader;
import com.tale.utils.JaegerConfig;
import io.opentracing.util.GlobalTracer;

/**
 * Tale启动类
 *
 * @author biezhi
 */
public class Application {

    public static void main(String[] args) throws Exception {
        // 初始化链路跟踪
        GlobalTracer.register(JaegerConfig.initTracer());

        Blade blade = Blade.me();
        TaleLoader.init(blade);
        blade.use(new ValidatorMiddleware(), new CsrfMiddleware()).start(Application.class, args);
    }

}