package com.ebp.identity.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ebp.identity.domain.model.Menu;
import com.ebp.identity.domain.repository.MenuRepository;
import com.ebp.identity.infrastructure.persistence.entity.IamMenuEntity;
import com.ebp.identity.infrastructure.persistence.mapper.IamMenuMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class MenuRepositoryImpl implements MenuRepository {

    private final IamMenuMapper iamMenuMapper;

    @Override
    public List<Menu> findVisibleByUser(Long userId, boolean platformAdmin) {
        List<IamMenuEntity> entities = platformAdmin
                ? iamMenuMapper.selectList(visibleQuery())
                : iamMenuMapper.selectByUser(userId);
        return entities.stream().map(this::toDomain).toList();
    }

    @Override
    public List<Menu> findAll() {
        return iamMenuMapper.selectList(new LambdaQueryWrapper<IamMenuEntity>()
                        .orderByAsc(IamMenuEntity::getSortNo)
                        .orderByAsc(IamMenuEntity::getId))
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Menu> findById(Long id) {
        return Optional.ofNullable(iamMenuMapper.selectById(id)).map(this::toDomain);
    }

    @Override
    public Menu save(Menu menu) {
        IamMenuEntity entity = toEntity(menu);
        iamMenuMapper.insert(entity);
        return toDomain(entity);
    }

    @Override
    public void update(Menu menu) {
        iamMenuMapper.updateById(toEntity(menu));
    }

    @Override
    public void delete(Long id) {
        iamMenuMapper.deleteById(id);
    }

    private LambdaQueryWrapper<IamMenuEntity> visibleQuery() {
        return new LambdaQueryWrapper<IamMenuEntity>()
                .eq(IamMenuEntity::getVisible, 1)
                .orderByAsc(IamMenuEntity::getSortNo)
                .orderByAsc(IamMenuEntity::getId);
    }

    private Menu toDomain(IamMenuEntity entity) {
        Menu menu = new Menu();
        menu.setId(entity.getId());
        menu.setParentId(entity.getParentId());
        menu.setMenuCode(entity.getMenuCode());
        menu.setMenuName(entity.getMenuName());
        menu.setMenuType(entity.getMenuType());
        menu.setPath(entity.getPath());
        menu.setComponent(entity.getComponent());
        menu.setIcon(entity.getIcon());
        menu.setPermissionCode(entity.getPermissionCode());
        menu.setSortNo(entity.getSortNo());
        menu.setVisible(entity.getVisible());
        menu.setKeepAlive(entity.getKeepAlive());
        return menu;
    }

    private IamMenuEntity toEntity(Menu menu) {
        IamMenuEntity entity = new IamMenuEntity();
        entity.setId(menu.getId());
        entity.setParentId(menu.getParentId() == null ? 0L : menu.getParentId());
        entity.setMenuCode(menu.getMenuCode());
        entity.setMenuName(menu.getMenuName());
        entity.setMenuType(menu.getMenuType());
        entity.setPath(menu.getPath());
        entity.setComponent(menu.getComponent());
        entity.setIcon(menu.getIcon());
        entity.setPermissionCode(menu.getPermissionCode());
        entity.setSortNo(menu.getSortNo());
        entity.setVisible(menu.getVisible());
        entity.setKeepAlive(menu.getKeepAlive());
        return entity;
    }
}
