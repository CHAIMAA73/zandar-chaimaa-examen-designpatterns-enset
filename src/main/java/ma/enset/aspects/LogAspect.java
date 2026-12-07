package ma.enset.aspects;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class LogAspect {

    // Toutes les méthodes du modèle applicatif (package ma.enset.model et ses sous-packages)
    @Pointcut("execution(* ma.enset.model..*(..))")
    public void methodesDuModele() {
    }

    @AfterReturning("methodesDuModele()")
    public void succes(JoinPoint joinPoint) {
        System.out.println("[LOG] " + joinPoint.getSignature().toShortString() + " -> succès");
    }

    @AfterThrowing(pointcut = "methodesDuModele()", throwing = "exception")
    public void echec(JoinPoint joinPoint, Throwable exception) {
        System.out.println("[LOG] " + joinPoint.getSignature().toShortString() + " -> exception "
                + exception.getClass().getSimpleName() + " : " + exception.getMessage());
    }
}