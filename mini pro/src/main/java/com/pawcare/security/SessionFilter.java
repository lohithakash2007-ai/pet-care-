package com.pawcare.security;

import com.pawcare.model.User;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class SessionFilter implements Filter {
    @Override public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)throws IOException,ServletException{
        HttpServletRequest req=(HttpServletRequest)request;HttpServletResponse res=(HttpServletResponse)response;
        String path=req.getRequestURI();
        boolean publicPath=path.startsWith("/api/auth")||path.startsWith("/css/")||path.startsWith("/js/")||path.startsWith("/assets/");
        if(!publicPath&&path.startsWith("/api/")){
            Object u=req.getSession(false)==null?null:req.getSession(false).getAttribute("USER");
            if(!(u instanceof User)){res.setStatus(401);res.setContentType("application/json");res.getWriter().write("{\"error\":\"Authentication required\"}");return;}
        }
        chain.doFilter(request,response);
    }
}
