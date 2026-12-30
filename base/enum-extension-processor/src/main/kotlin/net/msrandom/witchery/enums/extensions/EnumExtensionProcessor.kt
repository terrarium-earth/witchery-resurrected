package net.msrandom.witchery.enums.extensions

import com.google.auto.service.AutoService
import com.google.devtools.ksp.KspExperimental
import com.google.devtools.ksp.processing.*
import com.google.devtools.ksp.symbol.*
import kotlinx.serialization.json.*
import org.objectweb.asm.Type

@Suppress("unused")
@AutoService(SymbolProcessorProvider::class)
class EnumExtensionProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment) = EnumExtensionProcessor(environment)
}

class EnumExtensionProcessor(private val environment: SymbolProcessorEnvironment) : SymbolProcessor {
    @OptIn(KspExperimental::class)
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val annotated = resolver.getSymbolsWithAnnotation(ANNOTATION_NAME)
        val dependencyFiles = mutableListOf<KSFile>()

        val entries = buildJsonArray {
            for (property in annotated) {
                property as KSPropertyDeclaration

                val owner = property.parent as? KSClassDeclaration

                if (owner?.classKind != ClassKind.OBJECT) {
                    throw UnsupportedOperationException("Properties annotated with @EnumExtension must be inside an object")
                }

                val annotation = property.annotations.first {
                    it.shortName.asString() == ANNOTATION_SIMPLE_NAME && it.annotationType.resolve().declaration.qualifiedName?.asString() == ANNOTATION_NAME
                }

                val modId = annotation.arguments.first { it.name?.asString() == "modId" }.value.toString()
                val propertyName = property.simpleName.asString()

                fun type(declaration: KSDeclaration) = Type.getType(resolver.mapToJvmSignature(declaration))

                fun internalName(declaration: KSDeclaration) =
                    type(declaration).internalName

                val enumTypeName = internalName(property.type.element!!.typeArguments[0].type!!.resolve().declaration)

                val name = (annotation.arguments.first { it.name?.asString() == "name" }.value as String)
                    .takeUnless(String::isEmpty) ?: propertyName

                val enumValueName = "${modId.uppercase()}_$name"

                @Suppress("UNCHECKED_CAST")
                val constructorArguments = annotation.arguments.first { it.name?.asString() == "constructorArguments" }.value as List<KSType>

                val constructorSignature = Type.getMethodType(
                    Type.VOID_TYPE,
                    *constructorArguments.map { type(it.declaration) }.toTypedArray(),
                )

                var ownerClassName = internalName(owner)

                if (ownerClassName.endsWith($$"$Companion")) {
                    ownerClassName = ownerClassName.substring(0, ownerClassName.length - $$"$Companion".length)
                }

                val entryJson = buildJsonObject {
                    put("enum", enumTypeName)
                    put("name", enumValueName)
                    put("constructor", constructorSignature.descriptor)

                    putJsonObject("parameters") {
                        put("class", ownerClassName)
                        put("field", propertyName)
                    }
                }

                property.containingFile?.let(dependencyFiles::add)
                add(entryJson)
            }
        }

        if (entries.isNotEmpty()) {
            val enumExtensions = buildJsonObject {
                put("entries", entries)
            }

            environment.codeGenerator.createNewFileByPath(
                Dependencies(false, *dependencyFiles.toTypedArray()),
                "META-INF/enumextensions",
                "json",
            ).use {
                Json.encodeToStream(enumExtensions, it)
            }
        }

        return emptyList()
    }

    private companion object {
        const val ANNOTATION_SIMPLE_NAME = "EnumExtension"
        const val ANNOTATION_NAME = "net.msrandom.witchery.util.enums.$ANNOTATION_SIMPLE_NAME"
    }
}
