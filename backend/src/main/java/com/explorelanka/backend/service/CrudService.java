package com.explorelanka.backend.service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import java.util.List;
@Transactional
public abstract class CrudService<E, D> {
    protected final JpaRepository<E, Long> repository;
    protected CrudService(JpaRepository<E, Long> repository) {
        this.repository = repository;
    }
    @Transactional(readOnly = true)
    public List<E> findAll() {
        return repository.findAll();
    }
    @Transactional(readOnly = true)
    public E findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Record not found"));
    }
    public E create(D dto) {
        E entity = newEntity();
        apply(entity, dto);
        return repository.save(entity);
    }
    public E update(Long id, D dto) {
        E entity = findById(id);
        apply(entity, dto);
        return repository.save(entity);
    }
    public void delete(Long id) {
        repository.delete(findById(id));
        repository.flush();
    }
    protected abstract E newEntity();
    protected abstract void apply(E entity, D dto);
}
