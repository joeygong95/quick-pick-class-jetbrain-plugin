package com.github.joeygong95.quickpickclassjetbrainplugin.action

import com.intellij.ide.actions.RevealFileAction
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.module.ModuleUtil
import com.intellij.openapi.roots.CompilerModuleExtension
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.util.io.FileSystemUtil
import com.intellij.openapi.util.io.FileUtil
import com.intellij.psi.PsiJavaFile
import java.io.File

/**
 *
 * @author gongyu@hytto.com
 * @version 1.0.0
 * @date 2025/10/20
 */
class PopupDialogAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        if(project == null || file == null) {
            return
        }

        val module = ModuleUtil.findModuleForFile(file, project)
        val compilerModuleExtension = CompilerModuleExtension.getInstance(module)
        val outputDir = compilerModuleExtension?.compilerOutputPath?: run{
            Messages.showMessageDialog(project, "Compiler output path not set", "Error", Messages.getInformationIcon())
            return
        }

        val psiFile = e.getData(CommonDataKeys.PSI_FILE) as? PsiJavaFile ?: return

        val mainClass = psiFile.classes[0]
        val className = mainClass.name
        val packageName = psiFile.packageName

        val relativePath = buildString {
            if (packageName.isNotEmpty()) {
                append(packageName.replace('.', '/'))
                append('/')
            }
            append(className)
            append(".class")
        }
        val classFile = outputDir.findFileByRelativePath(relativePath)
        if(classFile != null) {
            classFile.let {
                RevealFileAction.openFile(File(it.path))
            }
        }else {
            Messages.showMessageDialog(project, "Class file not found", "Error", Messages.getInformationIcon())
        }
    }
}