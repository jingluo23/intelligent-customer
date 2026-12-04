package com.jingluo.customer.controller.knowledge;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.base.TableDataInfo;
import com.jingluo.customer.domain.entity.KnowledgeDocument;
import com.jingluo.customer.domain.entity.KnowledgeDocumentChunk;
import com.jingluo.customer.service.IKnowledgeDocumentService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 14:35
 * @Desc: 知识文档
 */
@RestController
@RequestMapping("/knowledge/document")
public class KnowledgeDocumentController extends BaseController {

    //知识文档业务处理接口: 文档与切分块的增删改查及解析编排
    private final IKnowledgeDocumentService knowledgeDocumentService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeDocumentController(IKnowledgeDocumentService knowledgeDocumentService) {
        this.knowledgeDocumentService = knowledgeDocumentService;
    }

    /**
     * 查询文档列表
     *
     * @param document 查询参数
     * @return 分页的文档列表
     */
    @GetMapping("/selectDocumentList")
    public TableDataInfo selectDocumentList(KnowledgeDocument document) {
        Page<KnowledgeDocument> page = knowledgeDocumentService.selectDocumentList(startPage(), document);
        return getDataTable(page);
    }

    /**
     * 根据文档ID查询文档信息
     *
     * @param docId 文档ID
     * @return 文档信息
     */
    @GetMapping("/selectDocumentByDocId/{docId}")
    public AjaxResult selectDocumentByDocId(@PathVariable Long docId) {
        return success(knowledgeDocumentService.selectDocumentByDocId(docId));
    }

    /**
     * 上传文档: 存盘并建档, 随后调用 AI 服务解析切分并落库
     *
     * @param file 上传的文件
     * @param categoryId 分类ID
     * @param docName 文档名称(为空时取原始文件名)
     * @return 是否建档成功
     */
    @PostMapping("/uploadDocument")
    public AjaxResult uploadDocument(@RequestParam("file") MultipartFile file,
                                     @RequestParam("categoryId") Long categoryId,
                                     @RequestParam("docName") String docName) {
        return toAjax(knowledgeDocumentService.uploadDocument(file, categoryId, docName));
    }

    /**
     * 重新解析文档: 读取已存文件重新调用 AI 服务解析切分
     *
     * @param docId 文档ID
     * @return 解析结果(成功提示或失败原因)
     */
    @PostMapping("/reparseDocument/{docId}")
    public AjaxResult reparseDocument(@PathVariable Long docId) {
        KnowledgeDocument document = knowledgeDocumentService.reparseDocument(docId);
        //解析成功返回成功提示, 失败时失败状态已落库, 直接回传失败原因
        if (BaseConstants.INTEGER_2.equals(document.getParseStatus())) {
            return success(BaseConstants.STRING_MSG_REPARSE_SUCCESS);
        }
        return error(BaseConstants.STRING_MSG_REPARSE_FAILED_PREFIX + document.getErrorMsg());
    }

    /**
     * 分页查询指定文档的切分块列表
     *
     * @param docId 文档ID
     * @return 分页的切分块列表
     */
    @GetMapping("/selectChunkList")
    public TableDataInfo selectChunkList(@RequestParam("docId") Long docId) {
        //从请求中取分页参数, 按docId过滤并按块序号升序
        Page<KnowledgeDocumentChunk> page = knowledgeDocumentService.selectChunkList(startPage(), docId);
        return getDataTable(page);
    }

    /**
     * 根据切分块ID查询切分块
     *
     * @param chunkId 切分块ID
     * @return 切分块信息
     */
    @GetMapping("/selectChunkByChunkId/{chunkId}")
    public AjaxResult selectChunkByChunkId(@PathVariable Long chunkId) {
        return success(knowledgeDocumentService.selectChunkByChunkId(chunkId));
    }

    /**
     * 修改切分块内容(重算字符数)
     *
     * @param chunk 切分块信息(只需 chunkId 与 content)
     * @return 是否修改成功
     */
    @PutMapping("/updateChunk")
    public AjaxResult updateChunk(@RequestBody KnowledgeDocumentChunk chunk) {
        return toAjax(knowledgeDocumentService.updateChunk(chunk));
    }

    /**
     * 删除切分块(支持逗号分隔批量), 并重算所属文档的切分块数
     *
     * @param chunkIds 切分块ID数组
     * @return 是否删除成功
     */
    @DeleteMapping("/deleteChunkByChunkIds/{chunkIds}")
    public AjaxResult deleteChunkByChunkIds(@PathVariable Long[] chunkIds) {
        return toAjax(knowledgeDocumentService.deleteChunkByChunkIds(chunkIds));
    }

    /**
     * 删除文档(支持逗号分隔批量), 同时清理切分块与磁盘文件
     *
     * @param docIds 文档ID数组
     * @return 是否删除成功
     */
    @DeleteMapping("/deleteDocumentByDocIds/{docIds}")
    public AjaxResult deleteDocumentByDocIds(@PathVariable Long[] docIds) {
        return toAjax(knowledgeDocumentService.deleteDocumentByDocIds(docIds));
    }
}
