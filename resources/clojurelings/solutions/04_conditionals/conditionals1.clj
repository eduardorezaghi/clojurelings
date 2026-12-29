(ns clojurelings.conditionals1
  (:require [clojure.test :refer [deftest is]]))

(defn bigger [a b]
  (if (>= a b) a b))

(def truthiness-answers
  {:nil-val      :falsy
   :false-val    :falsy
   :zero-val     :truthy
   :empty-string :truthy
   :empty-vec    :truthy})

(deftest conditionals-truthiness-test
  (is (= 10 (bigger 10 8)))
  (is (= 42 (bigger 32 42)))
  (is (= 5 (bigger 5 5)))
  (let [check #(if % :truthy :falsy)]
    (is (= {:nil-val      (check nil)
            :false-val    (check false)
            :zero-val     (check 0)
            :empty-string (check "")
            :empty-vec    (check [])}
           truthiness-answers))))
