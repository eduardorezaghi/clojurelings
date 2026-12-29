(ns clojurelings.collections1
  (:require [clojure.test :refer [deftest is]]))

;; Vectors `[1 2 3]` offer O(1) indexed access and `conj` adds to the END.
;; Lists `'(1 2 3)` are singly-linked and `conj` adds to the FRONT.

;; TODO: Complete each binding below.
(def vec-with-4 (conj [1 2 3] ___))
(def list-with-0 (conj '(1 2 3) ___))
(def third-item (nth [:a :b :c :d] ___))
(def middle-slice (subvec [10 20 30 40 50] ___ ___)) ;; should be [20 30 40]

;; Don't change the tests below!
(deftest vectors-and-lists-test
  (is (= [1 2 3 4] vec-with-4))
  (is (= '(0 1 2 3) list-with-0))
  (is (= :c third-item))
  (is (= [20 30 40] middle-slice)))
