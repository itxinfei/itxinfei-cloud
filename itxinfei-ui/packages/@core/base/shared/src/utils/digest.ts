/**
 * 生产基于内容的 md5，可自定义长度
 * @param content
 */
export async function generatorMd5(content: string): Promise<string> {
  const encoder = new TextEncoder();
  const data = encoder.encode(content);
  const hashBuffer = await crypto.subtle.digest('SHA-256', data);

  // 将二进制哈希转换为十六进制字符串
  return [...new Uint8Array(hashBuffer)]
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

/**
 * 生成Base64
 * @param content
 * @returns base64
 */
export function generatorBase64(content: string): string {
  return btoa(content);
}
