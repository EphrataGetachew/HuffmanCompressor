# Huffman Compressor Report

## 1. The tree for BANANA

BANANA has A = 3, B = 1 and N = 2. We first join the two smallest, B and N, which gives a node of 3. Then we join that node with A and get 6, which is the root.

```
        (6)
      0/   \1
      A    (3)
         0/   \1
         B     N
```

The second join is a tie, because both sides weigh 3. A goes on the left because its byte value is 65, and the smallest byte in the other node is 66 (B).

The codes are A = 0, B = 10 and N = 11.

## 2. Why no code is a prefix of another

Every byte is in a leaf, and a leaf has nothing below it. A code is the path from the root to a leaf. For one code to be the start of another, we would have to pass through one leaf to reach the other, and that can't happen. This is why the decoder always knows where a code ends.

## 3. Test results

Each file was compressed, then decompressed in a separate run, and the two files were compared byte by byte.

| Test | Original (bytes) | Archive (bytes) | Saved | Same after restoring |
|---|---|---|---|---|
| Empty file | 0 | 7 | N/A | Yes |
| 1,000 A's | 1000 | 15 | 98.50% | Yes |
| BANANA | 6 | 24 | -300.00% | Yes |
| ABCD | 4 | 28 | -600.00% | Yes |
| Bytes 0 to 255 | 256 | 1691 | -560.55% | Yes |
| BANANA x 1,000 | 6000 | 1156 | 80.73% | Yes |

We also tested three damaged archives: a wrong signature, a missing table line and a missing last byte. All three gave an error and no output file was written.

## 4. Why the two BANANA tests are different

Both files use the same codes, so the difference comes from the header. For BANANA the header is 22 bytes and the data is only 2 bytes, so the archive is bigger than the original. For BANANA x 1,000 the header is 31 bytes and the data is 1125 bytes. The header barely grew, but we save bits on every letter, so the file gets much smaller.

## 5. Running time and memory

n is the number of input bytes and k is the number of different bytes (at most 256).

- Counting the bytes: O(n)
- Building the tree: O(k log k)
- Packing and decoding: O(n), because the codes use at most 8 bits per byte on average

The total is O(n + k log k). Since k is never more than 256, the time mostly depends on n.

The extra memory is O(n + k). We load the whole file into memory, and the tree has at most 2k - 1 nodes. We also store the codes as strings, which can take up to O(k²) in the worst case, but this is small because k is at most 256.

**Choice of data structure.** We used Java's PriorityQueue. Building the tree needs k - 1 merges, and each one removes two nodes and adds one, which costs O(log k). With an unsorted list we would have to search the whole list for the smallest nodes in every merge, so building the tree would be O(k²).
