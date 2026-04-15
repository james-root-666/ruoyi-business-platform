package com.ruoyi.generator.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import java.util.ArrayList;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.GenConstants;
import com.ruoyi.common.core.text.CharsetKit;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.generator.domain.GenTable;
import com.ruoyi.generator.domain.GenTableColumn;
import com.ruoyi.generator.mapper.GenTableColumnMapper;
import com.ruoyi.generator.mapper.GenTableMapper;
import com.ruoyi.generator.util.GenUtils;
import com.ruoyi.generator.util.VelocityInitializer;
import com.ruoyi.generator.util.VelocityUtils;

/**
 * 业务 服务层实现
 */
@Service
public class GenTableServiceImpl implements IGenTableService
{
    private static final Logger log = LoggerFactory.getLogger(GenTableServiceImpl.class);

    @Autowired
    private GenTableMapper genTableMapper;

    @Autowired
    private GenTableColumnMapper genTableColumnMapper;

    /**
     * 查询业务信息
     *
     * @param id 业务ID
     * @return 业务信息
     */
    @Override
    public GenTable selectGenTableById(Long id)
    {
        GenTable genTable = genTableMapper.selectGenTableById(id);
        setTableFromOptions(genTable);
        return genTable;
    }

    /**
     * 查询业务列表
     *
     * @param genTable 业务信息
     * @return 业务集合
     */
    @Override
    public List<GenTable> selectGenTableList(GenTable genTable)
    {
        return genTableMapper.selectGenTableList(genTable);
    }

    /**
     * 查询据库列表
     *
     * @param genTable 业务信息
     * @return 数据库表集合
     */
    @Override
    public List<GenTable> selectDbTableList(GenTable genTable)
    {
        return genTableMapper.selectDbTableList(genTable);
    }

    /**
     * 查询据库列表
     *
     * @param tableNames 表名称组
     * @return 数据库表集合
     */
    @Override
    public List<GenTable> selectDbTableListByNames(String[] tableNames)
    {
        return genTableMapper.selectDbTableListByNames(tableNames);
    }

    /**
     * 查询所有表信息
     *
     * @return 表信息集合
     */
    @Override
    public List<GenTable> selectGenTableAll()
    {
        return genTableMapper.selectGenTableAll();
    }

    /**
     * 修改业务
     *
     * @param genTable 业务信息
     * @return 结果
     */
    @Override
    @Transactional
    public void updateGenTable(GenTable genTable)
    {
        Map<String, Object> params = genTable.getParams();
        if (StringUtils.isNotNull(params) && params.containsKey("otherSubTables"))
        {
            String jsonStr = JSON.toJSONString(params.get("otherSubTables"));
            JSONArray list = JSON.parseArray(jsonStr);

            for (int i = list.size() - 1; i >= 0; i--)
            {
                JSONObject item = list.getJSONObject(i);
                if (StringUtils.isEmpty(item.getString("tableName")))
                {
                    list.remove(i);
                }
            }
            params.put("otherSubTables", list);
        }
        String options = JSON.toJSONString(genTable.getParams());
        genTable.setOptions(options);
        int row = genTableMapper.updateGenTable(genTable);
        if (row > 0)
        {
            for (GenTableColumn genTableColumn : genTable.getColumns())
            {
                genTableColumnMapper.updateGenTableColumn(genTableColumn);
            }
        }
    }

    /**
     * 删除业务对象
     *
     * @param tableIds 需要删除的数据ID
     * @return 结果
     */
    @Override
    @Transactional
    public void deleteGenTableByIds(Long[] tableIds)
    {
        genTableMapper.deleteGenTableByIds(tableIds);
        genTableColumnMapper.deleteGenTableColumnByIds(tableIds);
    }

    /**
     * 创建表
     *
     * @param sql 创建表语句
     * @return 结果
     */
    @Override
    public boolean createTable(String sql)
    {
        return genTableMapper.createTable(sql) == 0;
    }

    /**
     * 导入表结构
     *
     * @param tableList 导入表列表
     */
    @Override
    @Transactional
    public void importGenTable(List<GenTable> tableList, String operName)
    {
        try
        {
            for (GenTable table : tableList)
            {
                String tableName = table.getTableName();
                GenUtils.initTable(table, operName);
                int row = genTableMapper.insertGenTable(table);
                if (row > 0)
                {
                    // 保存列信息
                    List<GenTableColumn> genTableColumns = genTableColumnMapper.selectDbTableColumnsByName(tableName);
                    for (GenTableColumn column : genTableColumns)
                    {
                        GenUtils.initColumnField(column, table);
                        genTableColumnMapper.insertGenTableColumn(column);
                    }
                }
            }
        }
        catch (Exception e)
        {
            throw new ServiceException("导入失败：" + e.getMessage());
        }
    }

    /**
     * 预览代码
     *
     * @param tableId 表编号
     * @return 预览数据列表
     */
    @Override
    public Map<String, String> previewCode(Long tableId)
    {
        Map<String, String> dataMap = new LinkedHashMap<>();
        // 查询表信息
        GenTable table = genTableMapper.selectGenTableById(tableId);
        // 设置主子表信息
        setSubTable(table);
        // 设置主键列信息
        setPkColumn(table);
        VelocityInitializer.initVelocity();

        VelocityContext context = VelocityUtils.prepareContext(table);

        // 获取模板列表
        List<String> templates = VelocityUtils.getTemplateList(table);
        for (String template : templates)
        {
            // 渲染模板
            StringWriter sw = new StringWriter();
            Template tpl = Velocity.getTemplate(template, Constants.UTF8);
            tpl.merge(context, sw);
            dataMap.put(template, sw.toString());
        }
        return dataMap;
    }

    /**
     * 生成代码（下载方式）
     *
     * @param tableName 表名称
     * @return 数据
     */
    @Override
    public byte[] downloadCode(String tableName)
    {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ZipOutputStream zip = new ZipOutputStream(outputStream);
        generatorCode(tableName, zip);
        IOUtils.closeQuietly(zip);
        return outputStream.toByteArray();
    }

    /**
     * 生成代码（自定义路径）
     *
     * @param tableName 表名称
     */
    @Override
    public void generatorCode(String tableName)
    {
        // 查询表信息
        GenTable table = genTableMapper.selectGenTableByName(tableName);
        // 设置主子表信息
        setSubTable(table);
        // 设置主键列信息
        setPkColumn(table);

        VelocityInitializer.initVelocity();

        VelocityContext context = VelocityUtils.prepareContext(table);

        // 获取模板列表
        List<String> templates = VelocityUtils.getTemplateList(table);
        for (String template : templates)
        {
            if (!StringUtils.containsAny(template, "sql.vm", "api.js.vm", "index.vue.vm", "index-tree.vue.vm"))
            {
                // 渲染模板
                StringWriter sw = new StringWriter();
                Template tpl = Velocity.getTemplate(template, Constants.UTF8);
                tpl.merge(context, sw);
                try
                {
                    String path = getGenPath(table, template);
                    FileUtils.writeStringToFile(new File(path), sw.toString(), CharsetKit.UTF_8);
                }
                catch (IOException e)
                {
                    throw new ServiceException("渲染模板失败，表名：" + table.getTableName());
                }
            }
        }
    }

    /**
     * 同步数据库
     *
     * @param tableName 表名称
     */
    @Override
    @Transactional
    public void synchDb(String tableName)
    {
        GenTable table = genTableMapper.selectGenTableByName(tableName);
        List<GenTableColumn> tableColumns = table.getColumns();
        Map<String, GenTableColumn> tableColumnMap = tableColumns.stream().collect(Collectors.toMap(GenTableColumn::getColumnName, Function.identity()));

        List<GenTableColumn> dbTableColumns = genTableColumnMapper.selectDbTableColumnsByName(tableName);
        if (StringUtils.isEmpty(dbTableColumns))
        {
            throw new ServiceException("同步数据失败，原表结构不存在");
        }
        List<String> dbTableColumnNames = dbTableColumns.stream().map(GenTableColumn::getColumnName).collect(Collectors.toList());

        dbTableColumns.forEach(column -> {
            GenUtils.initColumnField(column, table);
            if (tableColumnMap.containsKey(column.getColumnName()))
            {
                GenTableColumn prevColumn = tableColumnMap.get(column.getColumnName());
                column.setColumnId(prevColumn.getColumnId());
                if (column.isList())
                {
                    // 如果是列表，继续保留查询方式/字典类型选项
                    column.setDictType(prevColumn.getDictType());
                    column.setQueryType(prevColumn.getQueryType());
                }
                if (StringUtils.isNotEmpty(prevColumn.getIsRequired()) && !column.isPk()
                        && (column.isInsert() || column.isEdit())
                        && ((column.isUsableColumn()) || (!column.isSuperColumn())))
                {
                    column.setIsRequired(prevColumn.getIsRequired());
                    column.setHtmlType(prevColumn.getHtmlType());
                }
                genTableColumnMapper.updateGenTableColumn(column);
            }
            else
            {
                genTableColumnMapper.insertGenTableColumn(column);
            }
        });

        List<GenTableColumn> delColumns = tableColumns.stream().filter(column -> !dbTableColumnNames.contains(column.getColumnName())).collect(Collectors.toList());
        if (StringUtils.isNotEmpty(delColumns))
        {
            genTableColumnMapper.deleteGenTableColumns(delColumns);
        }
    }

    /**
     * 批量生成代码（下载方式）
     *
     * @param tableNames 表数组
     * @return 数据
     */
    @Override
    public byte[] downloadCode(String[] tableNames)
    {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ZipOutputStream zip = new ZipOutputStream(outputStream);
        for (String tableName : tableNames)
        {
            generatorCode(tableName, zip);
        }
        IOUtils.closeQuietly(zip);
        return outputStream.toByteArray();
    }

    /**
     * 查询表信息并生成代码
     */
    private void generatorCode(String tableName, ZipOutputStream zip)
    {
        // 查询表信息
        GenTable table = genTableMapper.selectGenTableByName(tableName);
        // 设置主子表信息
        setSubTable(table);
        // 设置主键列信息
        setPkColumn(table);

        VelocityInitializer.initVelocity();

        VelocityContext context = VelocityUtils.prepareContext(table);

        // 设置父表信息（用于子表生成时显示父表名称字段）
        setParentTableContext(context, tableName);

        // 获取模板列表
        List<String> templates = VelocityUtils.getTemplateList(table);
        for (String template : templates)
        {
            // 渲染模板
            StringWriter sw = new StringWriter();
            Template tpl = Velocity.getTemplate(template, Constants.UTF8);
            tpl.merge(context, sw);
            try
            {
                // 添加到zip
                zip.putNextEntry(new ZipEntry(VelocityUtils.getFileName(template, table)));
                IOUtils.write(sw.toString(), zip, Constants.UTF8);
                IOUtils.closeQuietly(sw);
                zip.flush();
                zip.closeEntry();
            }
            catch (IOException e)
            {
                log.error("渲染模板失败，表名：" + table.getTableName(), e);
            }
        }
    }

    /**
     * 修改保存参数校验
     *
     * @param genTable 业务信息
     */
    @Override
    public void validateEdit(GenTable genTable)
    {
        if (GenConstants.TPL_TREE.equals(genTable.getTplCategory()))
        {
            String options = JSON.toJSONString(genTable.getParams());
            JSONObject paramsObj = JSON.parseObject(options);
            if (StringUtils.isEmpty(paramsObj.getString(GenConstants.TREE_CODE)))
            {
                throw new ServiceException("树编码字段不能为空");
            }
            else if (StringUtils.isEmpty(paramsObj.getString(GenConstants.TREE_PARENT_CODE)))
            {
                throw new ServiceException("树父编码字段不能为空");
            }
            else if (StringUtils.isEmpty(paramsObj.getString(GenConstants.TREE_NAME)))
            {
                throw new ServiceException("树名称字段不能为空");
            }
        }
        else if (GenConstants.TPL_SUB.equals(genTable.getTplCategory()))
        {
            if (StringUtils.isEmpty(genTable.getSubTableName()))
            {
                throw new ServiceException("关联子表的表名不能为空");
            }
            else if (StringUtils.isEmpty(genTable.getSubTableFkName()))
            {
                throw new ServiceException("子表关联的外键名不能为空");
            }

            if (genTable.getParams() != null && genTable.getParams().containsKey("otherSubTables")) {
                Object otherTablesObj = genTable.getParams().get("otherSubTables");
                if (otherTablesObj != null) {
                    try {
                        String jsonStr = JSON.toJSONString(otherTablesObj);
                        JSONArray otherSubTables = JSON.parseArray(jsonStr);

                        // 改为检查表名+外键组合是否重复，允许同一表通过不同外键多次配置
                        List<String> allSubTableConfigs = new ArrayList<>();
                        if (StringUtils.isNotEmpty(genTable.getSubTableName()) && StringUtils.isNotEmpty(genTable.getSubTableFkName())) {
                            allSubTableConfigs.add(genTable.getSubTableName() + ":" + genTable.getSubTableFkName());
                        }

                        for (int i = 0; i < otherSubTables.size(); i++) {
                            JSONObject subTableConfig = otherSubTables.getJSONObject(i);
                            String subTableName = subTableConfig.getString("tableName");
                            String subFkName = subTableConfig.getString("fkName");

                            if (StringUtils.isNotEmpty(subTableName)) {
                                if (StringUtils.equals(subTableName, genTable.getTableName())) {
                                    throw new ServiceException("子表名称[" + subTableName + "]不能与当前表名相同");
                                }

                                // 检查表名+外键组合是否重复
                                String configKey = subTableName + ":" + subFkName;
                                if (allSubTableConfigs.contains(configKey)) {
                                    throw new ServiceException("子表[" + subTableName + "]的外键[" + subFkName + "]不能重复配置");
                                }

                                allSubTableConfigs.add(configKey);
                            }
                        }
                    } catch (Exception e) {
                        if (e instanceof ServiceException) {
                            throw e;
                        }
                    }
                }
            }
        }
    }

    /**
     * 设置主键列信息
     *
     * @param table 业务表信息
     */
    public void setPkColumn(GenTable table)
    {
        for (GenTableColumn column : table.getColumns())
        {
            if (column.isPk())
            {
                table.setPkColumn(column);
                break;
            }
        }
        if (StringUtils.isNull(table.getPkColumn()))
        {
            table.setPkColumn(table.getColumns().get(0));
        }
        if (GenConstants.TPL_SUB.equals(table.getTplCategory()) && StringUtils.isNotNull(table.getSubTable()))
        {
            for (GenTableColumn column : table.getSubTable().getColumns())
            {
                if (column.isPk())
                {
                    table.getSubTable().setPkColumn(column);
                    break;
                }
            }
            if (StringUtils.isNull(table.getSubTable().getPkColumn()))
            {
                table.getSubTable().setPkColumn(table.getSubTable().getColumns().get(0));
            }
        }
    }

    /**
     * 设置主子表信息
     *
     * @param table 业务表信息
     */
    public void setSubTable(GenTable table)
    {
        String subTableName = table.getSubTableName();
        List<GenTable> subTables = new ArrayList<>();
        if (StringUtils.isNotEmpty(subTableName))
        {
            table.setSubTable(genTableMapper.selectGenTableByName(subTableName));
            table.getSubTable().setSubTableFkName(table.getSubTableFkName());
            table.getSubTable().setSubTableFkLabelName(table.getSubTableFkLabelName());
            subTables.add(table.getSubTable());
        }

        if (StringUtils.isNotEmpty(table.getOptions()))
        {
            JSONObject paramsObj = JSON.parseObject(table.getOptions());
            JSONArray otherSubTables = paramsObj.getJSONArray("otherSubTables");
            if (otherSubTables != null)
            {
                for (int i = 0; i < otherSubTables.size(); i++)
                {
                    JSONObject subTableConfig = otherSubTables.getJSONObject(i);
                    String otherTableName = subTableConfig.getString("tableName");
                    String otherFkName = subTableConfig.getString("fkName");
                    String otherFkLabelName = subTableConfig.getString("fkLabelName");

                    if (StringUtils.isNotEmpty(otherTableName) && StringUtils.isNotEmpty(otherFkName))
                    {
                        GenTable otherSubTable = genTableMapper.selectGenTableByName(otherTableName);
                        if (otherSubTable != null)
                        {
                            otherSubTable.setSubTableFkName(otherFkName);
                            if (StringUtils.isNotEmpty(otherFkLabelName))
                            {
                                otherSubTable.setSubTableFkLabelName(otherFkLabelName);
                            }
                            subTables.add(otherSubTable);
                        }
                    }
                }
            }
        }
        table.setSubTables(subTables);

        if (subTables != null)
        {
            for (GenTable sub : subTables)
            {
                List<GenTable> parents = genTableMapper.selectParentTableBySubTableName(sub.getTableName());
                List<GenTable> validParents = new ArrayList<>();
                if (parents != null)
                {
                    for (GenTable p : parents)
                    {
                        // 这里设计子表的父表需要去除当前表本身和子表本身
                        if (!StringUtils.equals(table.getTableName(), p.getTableName()) && !StringUtils.equals(sub.getTableName(), p.getTableName()))
                        {
                            // 还要在父表的options中查询是否准确，因为前面的selectParentTableBySubTableName是基于模糊的查询
                            try {
                                String options = p.getOptions();
                                if (StringUtils.isNotEmpty(options)) {
                                    com.alibaba.fastjson2.JSONObject paramObj = com.alibaba.fastjson2.JSON.parseObject(options);
                                    com.alibaba.fastjson2.JSONArray otherSubTables = paramObj.getJSONArray("otherSubTables");
                                    if (otherSubTables != null) {
                                        for (int i = 0; i < otherSubTables.size(); i++) {
                                            com.alibaba.fastjson2.JSONObject subParam = otherSubTables.getJSONObject(i);
                                            if (StringUtils.equals(sub.getTableName(), subParam.getString("tableName"))) {
                                                setPkColumn(p);
                                                validParents.add(p);
                                                break;
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                // Keep default/null
                            }
                        }
                    }
                }
                sub.setParentTables(validParents);
            }
        }
    }

    /**
     * 设置父表信息到模板上下文（用于子表生成时显示父表名称字段）
     *
     * @param context Velocity上下文
     * @param tableName 当前表名称
     */
    public void setParentTableContext(VelocityContext context, String tableName)
    {
        // 查询是否有父表关联当前表作为子表
        List<GenTable> parentTables = genTableMapper.selectParentTableBySubTableName(tableName);
        if (StringUtils.isNotEmpty(parentTables))
        {
            List<Map<String, Object>> parentsCtx = new java.util.ArrayList<>();
            for (GenTable parentTable : parentTables)
            {
                // 要去除查询到和自己表一样的情况
                if (StringUtils.equals(tableName, parentTable.getTableName())) {
                    continue;
                }
                // 检查是否是父表设置的第一个子表（主要子表，在数据库中直接记录的）
                boolean isPrimaryMatch = StringUtils.equals(tableName, parentTable.getSubTableName());

                List<String[]> fkPairs = new ArrayList<>();
                
                if (isPrimaryMatch) {
                    // 主子表关联
                    String headerLabel = parentTable.getSubTableFkLabelName();
                    String fkName = parentTable.getSubTableFkName();
                    if (StringUtils.isNotEmpty(headerLabel) && StringUtils.isNotEmpty(fkName)) {
                        fkPairs.add(new String[]{headerLabel, fkName});
                    }
                } else {
                    // 在父表的options中查询其他子表配置
                    try {
                        String options = parentTable.getOptions();
                        if (StringUtils.isNotEmpty(options)) {
                            com.alibaba.fastjson2.JSONObject paramObj = com.alibaba.fastjson2.JSON.parseObject(options);
                            com.alibaba.fastjson2.JSONArray otherSubTables = paramObj.getJSONArray("otherSubTables");
                            if (otherSubTables != null) {
                                for (int i = 0; i < otherSubTables.size(); i++) {
                                    com.alibaba.fastjson2.JSONObject subParam = otherSubTables.getJSONObject(i);
                                    if (StringUtils.equals(tableName, subParam.getString("tableName"))) {
                                        String subHeaderLabel = subParam.getString("fkLabelName");
                                        String subFkName = subParam.getString("fkName");
                                        if (StringUtils.isNotEmpty(subHeaderLabel) && StringUtils.isNotEmpty(subFkName)) {
                                            fkPairs.add(new String[]{subHeaderLabel, subFkName});
                                        }
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        // Keep default/null
                    }
                }
                
                // 统一添加到上下文
                for (String[] pair : fkPairs) {
                    String headerLabel = pair[0];
                    String fkName = pair[1];
                    
                    setPkColumn(parentTable);

                    Map<String, Object> ctx = new LinkedHashMap<>();
                    ctx.put("parentTable", parentTable);
                    ctx.put("parentTableName", parentTable.getTableName());
                    ctx.put("parentTableFkName", fkName);
                    ctx.put("parentTableFkLabelName", StringUtils.uncapitalize(StringUtils.convertToCamelCase(headerLabel)));
                    ctx.put("parentTableFkLabelColumnName", headerLabel);
                    ctx.put("ParentClassName", parentTable.getClassName());
                    ctx.put("parentClassName", StringUtils.uncapitalize(parentTable.getClassName()));
                    ctx.put("parentPkColumn", parentTable.getPkColumn());
                    ctx.put("parentModuleName", parentTable.getModuleName());
                    ctx.put("parentBusinessName", parentTable.getBusinessName());
                    // 使用别名，检查是否重复
                    String extractedAlias = extractAliasFromFkName(fkName);
                    String alias = extractedAlias;
                    String labelPrefix = extractedAlias;  // 默认用 extractedAlias 作为标签前缀
                    // 检查 parentsCtx 中是否已存在相同的 alias
                    for (Map<String, Object> existingCtx : parentsCtx) {
                        if (StringUtils.equals(extractedAlias, (String) existingCtx.get("parentAlias"))) {
                            // 存在重复，当前的加上 className 前缀
                            String currentClassName = StringUtils.uncapitalize(parentTable.getClassName());
                            alias = currentClassName + StringUtils.capitalize(extractedAlias);
                            labelPrefix = currentClassName;  // 冲突时用 className 作为标签前缀
                            // 同时更新之前那个也加上前缀
                            String existingClassName = (String) existingCtx.get("parentClassName");
                            String updatedAlias = existingClassName + StringUtils.capitalize(extractedAlias);
                            existingCtx.put("parentAlias", updatedAlias);
                            existingCtx.put("ParentAlias", StringUtils.capitalize(updatedAlias));
                            existingCtx.put("parentLabelPrefix", existingClassName);
                            existingCtx.put("ParentLabelPrefix", StringUtils.capitalize(existingClassName));
                            break;
                        }
                    }
                    ctx.put("parentAlias", alias);
                    ctx.put("ParentAlias", StringUtils.capitalize(alias));
                    //修改字段的名称,原先是sizeSizeSizeName,修改为sizeSizeName
                    ctx.put("parentLabelPrefix", labelPrefix);
                    ctx.put("ParentLabelPrefix", StringUtils.capitalize(labelPrefix));
                    parentsCtx.add(ctx);
                }
            }

            if (!parentsCtx.isEmpty())
            {
                context.put("parentTables", parentsCtx);

                // 兼容旧版本：取第一个父表放入旧的上下文变量中
                Map<String, Object> firstParent = parentsCtx.get(0);
                for (Map.Entry<String, Object> entry : firstParent.entrySet())
                {
                    context.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    /**
     * 设置代码生成其他选项值
     *
     * @param genTable 设置后的生成对象
     */
    public void setTableFromOptions(GenTable genTable)
    {
        JSONObject paramsObj = JSON.parseObject(genTable.getOptions());
        if (StringUtils.isNotNull(paramsObj))
        {
            String treeCode = paramsObj.getString(GenConstants.TREE_CODE);
            String treeParentCode = paramsObj.getString(GenConstants.TREE_PARENT_CODE);
            String treeName = paramsObj.getString(GenConstants.TREE_NAME);
            Long parentMenuId = paramsObj.getLongValue(GenConstants.PARENT_MENU_ID);
            String parentMenuName = paramsObj.getString(GenConstants.PARENT_MENU_NAME);

            genTable.setTreeCode(treeCode);
            genTable.setTreeParentCode(treeParentCode);
            genTable.setTreeName(treeName);
            genTable.setParentMenuId(parentMenuId);
            genTable.setParentMenuName(parentMenuName);
        }
    }

    /**
     * 获取代码生成地址
     *
     * @param table 业务表信息
     * @param template 模板文件路径
     * @return 生成地址
     */
    public static String getGenPath(GenTable table, String template)
    {
        String genPath = table.getGenPath();
        if (StringUtils.equals(genPath, "/"))
        {
            return System.getProperty("user.dir") + File.separator + "src" + File.separator + VelocityUtils.getFileName(template, table);
        }
        return genPath + File.separator + VelocityUtils.getFileName(template, table);
    }

    /**
     * 从外键字段名中提取别名
     * 支持下划线命名（publisher_id）和驼峰命名（publisherId）
     *
     * @param fkColumnName 外键字段名
     * @return 提取的别名
     */
    public static String extractAliasFromFkName(String fkColumnName)
    {
        if (StringUtils.isEmpty(fkColumnName))
        {
            return fkColumnName;
        }
        String result = fkColumnName;
        if (result.contains("_"))
        {
            if (result.endsWith("_id"))
            {
                result = result.substring(0, result.length() - 3);
            }
            result = StringUtils.convertToCamelCase(result);
        }
        else if (result.endsWith("Id"))
        {
            result = result.substring(0, result.length() - 2);
        }
        return StringUtils.uncapitalize(result);
    }
}