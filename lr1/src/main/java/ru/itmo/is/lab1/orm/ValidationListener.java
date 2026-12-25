package ru.itmo.is.lab1.orm;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.Set;
import org.eclipse.persistence.descriptors.DescriptorEvent;
import org.eclipse.persistence.descriptors.DescriptorEventAdapter;

public class ValidationListener extends DescriptorEventAdapter {
    private final Validator validator;

    public ValidationListener(Validator validator) {
        this.validator = validator;
    }

    @Override
    public void preInsert(DescriptorEvent e) {
        check(e.getSource());
    }

    @Override
    public void preUpdateWithChanges(DescriptorEvent e) {
        check(e.getSource());
    }

    private void check(Object o) {
        Set<ConstraintViolation<Object>> v = validator.validate(o);
        if (!v.isEmpty()) {
            throw new ConstraintViolationException(v);
        }
    }
}
