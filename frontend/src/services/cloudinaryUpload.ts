const CLOUD_NAME = import.meta.env.VITE_CLOUDINARY_CLOUD_NAME
const UPLOAD_PRESET = import.meta.env.VITE_CLOUDINARY_UPLOAD_PRESET

export interface UploadedAttachment {
    fileUrl: string
    fileType: 'IMAGE' | 'FILE'
    fileSize: number
}

export async function uploadImageToCloudinary(file: File): Promise<UploadedAttachment> {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('upload_preset', UPLOAD_PRESET)

    const res = await fetch(
        `https://api.cloudinary.com/v1_1/${CLOUD_NAME}/image/upload`,
        { method: 'POST', body: formData }
    )

    if (!res.ok) {
        const err = await res.json().catch(() => null)
        throw new Error(err?.error?.message ?? 'Upload ảnh thất bại')
    }

    const data = await res.json()
    return {
        fileUrl: data.secure_url,
        fileType: 'IMAGE',
        fileSize: data.bytes,
    }
}

export async function uploadImagesToCloudinary(files: File[]): Promise<UploadedAttachment[]> {
    return Promise.all(files.map(uploadImageToCloudinary))
}